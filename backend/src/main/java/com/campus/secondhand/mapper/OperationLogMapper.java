package com.campus.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.secondhand.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;


/**
 * 【文件职责】对应数据库表 operation_log，继承 BaseMapper
 * 【所在层】数据访问层（Mapper/DAO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
