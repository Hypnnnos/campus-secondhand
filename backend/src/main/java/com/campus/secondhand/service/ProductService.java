package com.campus.secondhand.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.secondhand.common.BusinessException;
import com.campus.secondhand.dto.ProductDTO;
import com.campus.secondhand.dto.ProductQuery;
import com.campus.secondhand.entity.Category;
import com.campus.secondhand.entity.MerchantLevel;
import com.campus.secondhand.entity.Product;
import com.campus.secondhand.entity.ProductImage;
import com.campus.secondhand.entity.Review;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.mapper.CategoryMapper;
import com.campus.secondhand.mapper.MerchantLevelMapper;
import com.campus.secondhand.mapper.ProductImageMapper;
import com.campus.secondhand.mapper.ProductMapper;
import com.campus.secondhand.mapper.ReviewMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【文件职责】商品业务：搜索、详情、发布、编辑、上下架、审核、店铺
 * 【所在层】业务层（Service）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;
    private final ProductImageMapper productImageMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final MerchantLevelMapper merchantLevelMapper;
    private final ReviewMapper reviewMapper;

    /**
     * 公开商品分页：调用 XML 动态 SQL 查商品，再给每条商品补上图片列表。
     * 排序、关键词、分类、价格区间都在 XML 里拼。
     */
    public IPage<Product> page(ProductQuery query) {
        IPage<Product> result = productMapper.selectProductPage(
                new Page<>(query.getPage(), query.getSize()), query);
        result.getRecords().forEach(p -> p.setImages(images(p.getId())));
        return result;
    }

    /** 商品详情：查商品 + 多图 + 店铺名/等级。 */
    public Product detail(Long id) {
        Product product = productMapper.selectProductDetail(id);
        if (product == null) {
            throw new BusinessException("商品不存在或已删除");
        }
        product.setImages(images(id));
        return product;
    }

    /** 查商品多图，按 sort 排序，返回 URL 列表。 */
    public List<String> images(Long productId) {
        List<ProductImage> list = productImageMapper.selectList(new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, productId)
                .orderByAsc(ProductImage::getSort));
        return list.stream().map(ProductImage::getUrl).toList();
    }

    /**
     * 商家发布商品：先校验商家资格，再插 product（状态0待审核），最后保存多图。
     * 如果没传封面，就用第一张图当封面。
     */
    @Transactional
    public Long save(ProductDTO dto) {
        User merchant = requireMerchant();
        Product product = new Product();
        BeanUtil.copyProperties(dto, product, "id", "images");
        product.setMerchantId(merchant.getId());
        product.setStatus(0);
        product.setSales(0);
        product.setGoodRate(new BigDecimal("100.00"));
        product.setRejectReason(null);
        if (product.getCoverImage() == null && dto.getImages() != null && !dto.getImages().isEmpty()) {
            product.setCoverImage(dto.getImages().get(0));
        }
        productMapper.insert(product);
        saveImages(product.getId(), dto.getImages());
        return product.getId();
    }

    /**
     * 商家编辑商品：只能改自己的；修改后状态回到0，需要管理员重新审核。
     * 图片先删后插，保证和前端传的列表一致。
     */
    @Transactional
    public void update(ProductDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("缺少商品ID");
        }
        Product product = productMapper.selectById(dto.getId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getMerchantId().equals(UserContext.userId())) {
            throw new BusinessException(403, "只能修改自己的商品");
        }
        BeanUtil.copyProperties(dto, product, "id", "merchantId", "status", "sales", "goodRate", "images");
        product.setStatus(0);
        product.setRejectReason(null);
        if (product.getCoverImage() == null && dto.getImages() != null && !dto.getImages().isEmpty()) {
            product.setCoverImage(dto.getImages().get(0));
        }
        productMapper.updateById(product);
        productImageMapper.delete(new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, product.getId()));
        saveImages(product.getId(), dto.getImages());
    }

    /** 保存商品多图：url 为空跳过，sort 按数组顺序。 */
    private void saveImages(Long productId, List<String> urls) {
        if (urls == null) {
            return;
        }
        int sort = 0;
        for (String url : urls) {
            if (url == null || url.isBlank()) {
                continue;
            }
            ProductImage image = new ProductImage();
            image.setProductId(productId);
            image.setUrl(url);
            image.setSort(sort++);
            productImageMapper.insert(image);
        }
    }

    /**
     * 发布商品前的商家校验：必须是商家、已审核、店铺未关闭、未被限时封禁。
     * 任何一条不满足都抛业务异常。
     */
    private User requireMerchant() {
        User merchant = userMapper.selectById(UserContext.userId());
        if (merchant == null || !"MERCHANT".equals(merchant.getRole())) {
            throw new BusinessException(403, "只有商家可以发布商品");
        }
        if (merchant.getStatus() != 1) {
            throw new BusinessException("账号尚未通过审核，不能发布商品");
        }
        if (merchant.getShopStatus() != null && merchant.getShopStatus() == 1) {
            throw new BusinessException("店铺已被关闭，不能发布商品");
        }
        if (merchant.getBanUntil() != null && merchant.getBanUntil().isAfter(LocalDateTime.now())) {
            throw new BusinessException("因违规被限制发布商品，解除时间：" + merchant.getBanUntil());
        }
        return merchant;
    }

    /** 商家自己的商品分页：强制把 merchantId 设成当前登录用户，防止看别人的商品。 */
    public IPage<Product> merchantPage(ProductQuery query) {
        query.setMerchantId(UserContext.userId());
        IPage<Product> result = productMapper.selectProductPage(
                new Page<>(query.getPage(), query.getSize()), query);
        result.getRecords().forEach(p -> p.setImages(images(p.getId())));
        return result;
    }

    /** 下架：状态改为4。 */
    public void offShelf(Long id) {
        changeStatus(id, 4);
    }

    /** 重新上架：只有状态4才能操作，改回1在售。 */
    public void onShelf(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getMerchantId().equals(UserContext.userId())) {
            throw new BusinessException(403, "只能操作自己的商品");
        }
        if (product.getStatus() != 4) {
            throw new BusinessException("只有在已下架状态才能重新上架");
        }
        product.setStatus(1);
        productMapper.updateById(product);
    }

    /** 改商品状态的公共方法：先校验商品存在且属于当前商家。 */
    private void changeStatus(Long id, int status) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getMerchantId().equals(UserContext.userId())) {
            throw new BusinessException(403, "只能操作自己的商品");
        }
        product.setStatus(status);
        productMapper.updateById(product);
    }

    /** 删除商品：商家只能删自己的，管理员可以删任意；实际是逻辑删除。 */
    public void delete(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getMerchantId().equals(UserContext.userId()) && !"ADMIN".equals(UserContext.require().getRole())) {
            throw new BusinessException(403, "没有权限删除该商品");
        }
        productMapper.deleteById(id);
    }

    /** 管理员审核商品：通过→1在售，驳回→5并记录原因。 */
    public void audit(Long id, boolean pass, String remark) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        product.setStatus(pass ? 1 : 5);
        product.setRejectReason(pass ? null : remark);
        productMapper.updateById(product);
    }

    /** 店铺主页：商家信息 + 在售商品 + 服务评价。 */
    public Map<String, Object> shop(Long merchantId) {
        User merchant = userMapper.selectById(merchantId);
        if (merchant == null || !"MERCHANT".equals(merchant.getRole())) {
            throw new BusinessException("店铺不存在");
        }
        List<Product> products = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchantId)
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getCreateTime));
        products.forEach(p -> p.setImages(images(p.getId())));
        Map<String, Object> result = new HashMap<>();
        result.put("merchant", merchant);
        result.put("products", products);
        result.put("reviews", reviewMapper.selectByToUser(merchantId, "MERCHANT"));
        return result;
    }

    /** 公开分类列表，按 sort 排序，只返回启用的。 */
    public List<Category> categories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort));
    }

    /** 商品评价列表。 */
    public List<Review> productReviews(Long productId) {
        return reviewMapper.selectByProduct(productId);
    }

    /** 商家等级与费率列表，前端下拉框用。 */
    public List<MerchantLevel> levels() {
        return merchantLevelMapper.selectList(new LambdaQueryWrapper<MerchantLevel>()
                .orderByAsc(MerchantLevel::getLevel));
    }

    /** 根据商品评价重新计算好评率：平均星级 × 20。 */
    public void refreshGoodRate(Long productId) {
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getProductId, productId)
                .eq(Review::getType, "PRODUCT"));
        if (reviews.isEmpty()) {
            return;
        }
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(5);
        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, productId)
                .set(Product::getGoodRate, BigDecimal.valueOf(avg * 20).setScale(2, java.math.RoundingMode.HALF_UP)));
    }
}
