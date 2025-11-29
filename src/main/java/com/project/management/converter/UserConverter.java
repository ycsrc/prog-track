package com.project.management.converter;

import com.project.management.dto.UserDTO;
import com.project.management.dto.UserUpdateDTO;
import com.project.management.entity.User;
import com.project.management.vo.UserVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 用户转换器
 */
@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserConverter {

    UserConverter INSTANCE = Mappers.getMapper(UserConverter.class);

    /**
     * DTO转Entity
     */
    User toEntity(UserDTO dto);

    /**
     * Entity转VO
     */
    UserVO toVO(User entity);

    /**
     * Entity列表转VO列表
     */
    List<UserVO> toVOList(List<User> entityList);

    /**
     * 更新Entity
     */
    void updateEntity(UserUpdateDTO dto, @MappingTarget User entity);
}
