package com.campus.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.secondhand.entity.MerchantApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MerchantApplyMapper extends BaseMapper<MerchantApply> {

    List<MerchantApply> selectListWithUser(@Param("status") Integer status);
}
