package com.cosmosworks.service;

import com.cosmosworks.dto.user.*;
import com.cosmosworks.common.vo.PageResult;
import java.util.List;

public interface UserService {
    UserVO login(UserLoginDTO dto);
    void register(UserRegisterDTO dto);
    PageResult<UserVO> list(Integer pageNum, Integer pageSize, String username, Integer status);
    UserVO getById(Long id);
    void create(UserCreateDTO dto);
    void update(UserUpdateDTO dto);
    void delete(Long id);
    void resetPassword(Long id);
    void updatePassword(String oldPassword, String newPassword);
    void updateAvatar(String avatar);
    void assignRoles(Long userId, List<Long> roleIds);
    UserVO getCurrentUser();
}