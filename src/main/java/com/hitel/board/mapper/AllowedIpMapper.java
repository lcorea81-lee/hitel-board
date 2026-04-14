package com.hitel.board.mapper;

import com.hitel.board.dto.AllowedIpDto;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AllowedIpMapper {

    @Select("SELECT * FROM allowed_ips ORDER BY id ASC")
    List<AllowedIpDto> selectAll();

    @Select("SELECT * FROM allowed_ips WHERE enabled = true ORDER BY id ASC")
    List<AllowedIpDto> selectEnabled();

    @Select("SELECT * FROM allowed_ips WHERE id = #{id}")
    AllowedIpDto selectById(Long id);

    @Insert("INSERT INTO allowed_ips (ip_address, description, enabled, created_at, updated_at) " +
            "VALUES (#{ipAddress}, #{description}, #{enabled}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AllowedIpDto dto);

    @Update("UPDATE allowed_ips SET ip_address=#{ipAddress}, description=#{description}, " +
            "enabled=#{enabled}, updated_at=NOW() WHERE id=#{id}")
    int update(AllowedIpDto dto);

    @Update("UPDATE allowed_ips SET enabled=#{enabled}, updated_at=NOW() WHERE id=#{id}")
    int updateEnabled(@Param("id") Long id, @Param("enabled") boolean enabled);

    @Delete("DELETE FROM allowed_ips WHERE id = #{id}")
    int delete(Long id);
}
