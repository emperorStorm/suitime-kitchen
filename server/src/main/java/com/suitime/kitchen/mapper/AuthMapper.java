package com.suitime.kitchen.mapper;

import com.suitime.kitchen.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuthMapper {

    long countUsers();

    User selectUserById(@Param("id") Long id);

    User selectUserByPhone(@Param("phone") String phone);

    void insertUser(User user);

    void updateCurrentKitchen(@Param("userId") Long userId, @Param("kitchenId") Long kitchenId);

    Long selectIdentityUserId(@Param("provider") String provider, @Param("openid") String openid);

    void insertIdentity(@Param("userId") Long userId, @Param("provider") String provider, @Param("openid") String openid);
}
