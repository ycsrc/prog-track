package com.project.management.converter;

import com.project.management.dto.PermissionDTO;
import com.project.management.dto.PermissionUpdateDTO;
import com.project.management.entity.Permission;
import com.project.management.vo.PermissionVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 权限转换器
 */
@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PermissionConverter {

    PermissionConverter INSTANCE = Mappers.getMapper(PermissionConverter.class);

    /**
     * DTO转Entity
     */
    Permission toEntity(PermissionDTO dto);

    /**
     * Entity转VO
     */
    PermissionVO toVO(Permission entity);

    /**
     * Entity列表转VO列表
     */
    List<PermissionVO> toVOList(List<Permission> entityList);

    /**
     * 更新Entity
     */
    void updateEntity(PermissionUpdateDTO dto, @MappingTarget Permission entity);
}
