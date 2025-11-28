package com.project.management.converter;

import com.project.management.dto.RoleDTO;
import com.project.management.dto.RoleUpdateDTO;
import com.project.management.entity.Role;
import com.project.management.vo.RoleVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 角色转换器
 */
@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface RoleConverter {

    RoleConverter INSTANCE = Mappers.getMapper(RoleConverter.class);

    /**
     * DTO转Entity
     */
    Role toEntity(RoleDTO dto);

    /**
     * Entity转VO
     */
    RoleVO toVO(Role entity);

    /**
     * Entity列表转VO列表
     */
    List<RoleVO> toVOList(List<Role> entityList);

    /**
     * 更新Entity
     */
    void updateEntity(RoleUpdateDTO dto, @MappingTarget Role entity);
}
