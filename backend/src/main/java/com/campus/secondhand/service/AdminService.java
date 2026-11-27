package com.campus.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.secondhand.common.BusinessException;
import com.campus.secondhand.dto.BlacklistDTO;
import com.campus.secondhand.dto.ProductQuery;
import com.campus.secondhand.entity.Banner;
import com.campus.secondhand.entity.Blacklist;
import com.campus.secondhand.entity.Category;
import com.campus.secondhand.entity.MerchantApply;
import com.campus.secondhand.entity.MerchantLevel;
import com.campus.secondhand.entity.OperationLog;
import com.campus.secondhand.entity.Orders;
import com.campus.secondhand.entity.Product;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.mapper.BannerMapper;
import com.campus.secondhand.mapper.BlacklistMapper;
import com.campus.secondhand.mapper.CategoryMapper;
import com.campus.secondhand.mapper.MerchantApplyMapper;
import com.campus.secondhand.mapper.MerchantLevelMapper;
import com.campus.secondhand.mapper.OperationLogMapper;
import com.campus.secondhand.mapper.OrdersMapper;
import com.campus.secondhand.mapper.ProductMapper;
import com.campus.secondhand.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 【文件职责】后台业务：看板、审核、等级、分类、轮播、黑名单、日志
 * 【所在层】业务层（Service）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final MerchantApplyMapper merchantApplyMapper;
    private final MerchantLevelMapper merchantLevelMapper;
    private final OrdersMapper ordersMapper;
    private final OperationLogMapper operationLogMapper;
    private final BlacklistMapper blacklistMapper;
    private final CategoryMapper categoryMapper;
    private final BannerMapper bannerMapper;
    private final UserService userService;
    private final ProductService productService;

    public Map<String, Object> stats() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("userCount", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "USER")));
        map.put("merchantCount", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "MERCHANT")));
        map.put("productCount", productMapper.selectCount(null));
        map.put("orderCount", ordersMapper.selectCount(null));
        map.put("pendingUsers", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getStatus, 0)));
        map.put("pendingProducts", productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getStatus, 0)));
        map.put("pendingApplies", merchantApplyMapper.selectCount(new LambdaQueryWrapper<MerchantApply>().eq(MerchantApply::getStatus, 0)));

        List<Orders> settled = ordersMapper.selectList(new LambdaQueryWrapper<Orders>().eq(Orders::getStatus, 20));
        BigDecimal gmv = settled.stream().map(Orders::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal fee = settled.stream().map(Orders::getFeeAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        map.put("gmv", gmv);
        map.put("platformFee", fee);
        map.put("todayOrders", ordersMapper.selectCount(new LambdaQueryWrapper<Orders>()
                .ge(Orders::getCreateTime, LocalDate.now().atStartOfDay())));
        return map;
    }

    public IPage<User> userPage(String keyword, String role, Integer status, long page, long size) {
        return userService.page(keyword, role, status, page, size);
    }

    public void auditUser(Long id, boolean pass, String remark) {
        userService.audit(id, pass, remark);
    }

    public List<MerchantApply> merchantApplies(Integer status) {
        return merchantApplyMapper.selectListWithUser(status);
    }

    public void auditApply(Long applyId, boolean pass, String remark) {
        MerchantApply apply = merchantApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new BusinessException("申请记录不存在");
        }
        userService.audit(apply.getUserId(), pass, remark);
    }

    public IPage<Product> productPage(Integer status, long page, long size) {
        ProductQuery query = new ProductQuery();
        query.setStatus(status == null ? -1 : status);
        query.setPage(page);
        query.setSize(size);
        return productService.page(query);
    }

    public void auditProduct(Long id, boolean pass, String remark) {
        productService.audit(id, pass, remark);
    }

    public List<MerchantLevel> levels() {
        return merchantLevelMapper.selectList(new LambdaQueryWrapper<MerchantLevel>()
                .orderByAsc(MerchantLevel::getLevel));
    }

    public void updateLevel(MerchantLevel level) {
        if (level.getId() == null) {
            throw new BusinessException("缺少等级ID");
        }
        MerchantLevel old = merchantLevelMapper.selectById(level.getId());
        if (old == null) {
            throw new BusinessException("等级不存在");
        }
        merchantLevelMapper.updateById(level);
    }

    public IPage<OperationLog> logs(long page, long size) {
        return operationLogMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<OperationLog>().orderByDesc(OperationLog::getCreateTime));
    }

    public List<Blacklist> blacklist(Long merchantId) {
        return blacklistMapper.selectListWithUser(merchantId);
    }

    @Transactional
    public void addBlacklist(Long merchantId, BlacklistDTO dto) {
        Long exists = blacklistMapper.selectCount(new LambdaQueryWrapper<Blacklist>()
                .eq(Blacklist::getMerchantId, merchantId)
                .eq(Blacklist::getUserId, dto.getUserId()));
        if (exists > 0) {
            throw new BusinessException("该用户已在黑名单中");
        }
        Blacklist blacklist = new Blacklist();
        blacklist.setMerchantId(merchantId);
        blacklist.setUserId(dto.getUserId());
        blacklist.setReason(dto.getReason());
        blacklistMapper.insert(blacklist);
    }

    public void removeBlacklist(Long id) {
        blacklistMapper.deleteById(id);
    }

    public void removeMerchantBlacklist(Long id, Long merchantId) {
        Blacklist blacklist = blacklistMapper.selectById(id);
        if (blacklist == null || !blacklist.getMerchantId().equals(merchantId)) {
            throw new BusinessException(403, "只能删除自己设置的黑名单");
        }
        blacklistMapper.deleteById(id);
    }

    public List<Category> allCategories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
    }

    public void saveCategory(Category category) {
        category.setId(null);
        categoryMapper.insert(category);
    }

    public void updateCategory(Category category) {
        categoryMapper.updateById(category);
    }

    public void deleteCategory(Integer id) {
        Long count = productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getCategoryId, id));
        if (count > 0) {
            throw new BusinessException("该分类下还有商品，不能删除");
        }
        categoryMapper.deleteById(id);
    }

    public List<Banner> banners() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSort));
    }

    public void saveBanner(Banner banner) {
        banner.setId(null);
        bannerMapper.insert(banner);
    }

    public void updateBanner(Banner banner) {
        bannerMapper.updateById(banner);
    }

    public void deleteBanner(Long id) {
        bannerMapper.deleteById(id);
    }
}
