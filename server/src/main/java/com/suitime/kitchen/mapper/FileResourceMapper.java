package com.suitime.kitchen.mapper;

import com.suitime.kitchen.entity.FileResource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FileResourceMapper {

    void insertFile(FileResource file);

    FileResource selectFileById(@Param("id") String id);
}
