package com.ghost.frame.modules.user.service;

import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.user.dto.*;
import com.ghost.frame.modules.user.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ghost.frame.modules.user.vo.CurrentUserVO;
import com.ghost.frame.modules.user.vo.LoginRequestVO;
import com.ghost.frame.modules.user.vo.UserPageVO;
import com.ghost.frame.modules.user.vo.UserVO;
import jakarta.validation.Valid;

/**
* @author 34592
* @description 针对表【user(用户表)】的数据库操作Service
* @createDate 2026-08-09 11:07:24
*/
public interface UserService extends IService<User> {
  /**
   * 登录
   * @param loginRequestDTO 登录参数
   * @return 登录结果
   */
  LoginRequestVO login(@Valid LoginRequestDTO loginRequestDTO);
  /**
   * 注册
   * @param registerRequestDTO 注册参数
   * @return 注册结果
   */
  LoginRequestVO register(@Valid RegisterRequestDTO registerRequestDTO);
  /**
   * 获取当前用户
   * @param userId 用户ID
   * @return 当前用户
   */
  CurrentUserVO obtainTheCurrentUser(Long userId);
  /**
   * 刷新Token
   * @param refreshRequestDTO 刷新Token参数
   * @return 刷新Token结果
   */
  LoginRequestVO refresh(@Valid RefreshRequestDTO refreshRequestDTO);
  /**
   * 分页查询用户
   * @param dto 分页查询参数
   * @return 分页查询结果
   */
  PageResult<UserPageVO> pageUsers(@Valid UserPageDTO dto);
  /**
   * 根据用户ID获取用户
   * @param userId 用户ID
   * @return 用户
   */
  UserVO getByUserId(Long userId);
  /**
   * 添加用户
   * @param newUserDTO 新增用户参数
   * @return 添加结果
   */
  String addUser(NewUserDTO newUserDTO);
  /**
   * 更新用户
   * @param newUserDTO 更新用户参数
   * @return 更新结果
   */
  String updateUser(NewUserDTO newUserDTO);
  /**
   * 删除用户
   * @param userId 用户 ID
   * @return 删除结果
   */
  String deleteUser(Long userId);
}
