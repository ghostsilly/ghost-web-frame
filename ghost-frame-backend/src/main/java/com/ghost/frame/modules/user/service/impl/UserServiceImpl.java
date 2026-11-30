package com.ghost.frame.modules.user.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ghost.frame.common.throwable.enums.ErrorCode;
import com.ghost.frame.common.throwable.exception.BusinessException;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.user.dto.LoginRequestDTO;
import com.ghost.frame.modules.user.dto.RefreshRequestDTO;
import com.ghost.frame.modules.user.dto.RegisterRequestDTO;
import com.ghost.frame.modules.user.dto.UserPageDTO;
import com.ghost.frame.modules.user.entity.User;
import com.ghost.frame.modules.common.enums.DeleteFlag;
import com.ghost.frame.modules.user.enums.UserRole;
import com.ghost.frame.modules.user.enums.UserStatus;
import com.ghost.frame.modules.user.service.UserService;
import com.ghost.frame.modules.user.mapper.UserMapper;
import com.ghost.frame.modules.user.vo.LoginRequestVO;
import com.ghost.frame.modules.user.vo.UserPageVO;
import com.ghost.frame.modules.user.vo.UserVO;
import com.ghost.frame.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
* @author 34592
* @description 针对表【user(用户表)】的数据库操作Service实现
* @createDate 2026-08-09 11:07:24
*/
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService{
  @Autowired
  private UserMapper userMapper;
  @Autowired
  private PasswordEncoder passwordEncoder;
  @Autowired
  private JwtUtil jwtUtil;

  @Override
  public LoginRequestVO login(LoginRequestDTO loginRequestDTO) {
    User user = userMapper.selectOne(
        new LambdaQueryWrapper<User>()
            .eq(User::getUsername, loginRequestDTO.getUsername())
            .eq(User::getDeleted, DeleteFlag.NOT_DELETED)
    );
    
    if (ObjectUtil.isAllEmpty(user) || !passwordEncoder.matches(loginRequestDTO.getPassword(), user.getPassword())){
      log.warn("登录失败，用户名：{}，失败原因：{}", loginRequestDTO.getUsername(), ErrorCode.USERNAME_OR_PASSWORD_ERROR.getMessage());
      throw new BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR);
    }
    if (user.getStatus().equals(UserStatus.LOCKED)){
      log.warn("登录失败，用户名：{}，失败原因：{}", loginRequestDTO.getUsername(), ErrorCode.USER_DISABLED.getMessage());
      throw new BusinessException(ErrorCode.USER_DISABLED);
    }
    log.info("登录成功，用户名：{}，用户id：{}", user.getUsername(), user.getId());
    return new LoginRequestVO(
        user.getId(), 
        user.getNickname(), 
        user.getUsername(), 
        user.getRole(), 
        jwtUtil.generateAccessToken(user.getId(), user.getUsername()),
        jwtUtil.generateRefreshToken(user.getId(), user.getUsername())
    );
  }

  @Override
  public LoginRequestVO register(RegisterRequestDTO registerRequestDTO) {
    User userOne = userMapper.selectOne(
        new LambdaQueryWrapper<User>().eq(User::getUsername, registerRequestDTO.getUsername())
    );

    User user = new User();

    Long l = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getNickname, registerRequestDTO.getNickname()));

    if (l > 0){
      throw new BusinessException(ErrorCode.NICKNAME_EXISTS);
    }

    if (ObjectUtil.isNotEmpty(userOne)){
      if (userOne.getDeleted().equals(DeleteFlag.NOT_DELETED)){
        throw new BusinessException(ErrorCode.USERNAME_EXISTS);
      }
      
      user.setId(userOne.getId());
      user.setNickname(registerRequestDTO.getNickname());
      user.setUsername(registerRequestDTO.getUsername());
      user.setPassword(passwordEncoder.encode(registerRequestDTO.getPassword()));
      user.setRole(UserRole.USER);
      user.setStatus(UserStatus.NORMAL);
      user.setDeleted(DeleteFlag.NOT_DELETED);
      
      userMapper.update(
          user, new LambdaQueryWrapper<User>().eq(User::getId, userOne.getId())
      );

      return new LoginRequestVO(
          user.getId(),
          user.getNickname(),
          user.getUsername(),
          user.getRole(),
          jwtUtil.generateAccessToken(user.getId(), user.getUsername()),
          jwtUtil.generateRefreshToken(user.getId(), user.getUsername())
      );
    }
    
    user.setNickname(registerRequestDTO.getNickname());
    user.setUsername(registerRequestDTO.getUsername());
    user.setPassword(passwordEncoder.encode(registerRequestDTO.getPassword()));
    user.setRole(UserRole.USER);
    user.setStatus(UserStatus.NORMAL);
    user.setDeleted(DeleteFlag.NOT_DELETED);
    
    userMapper.insert(user);

    return new LoginRequestVO(
        user.getId(),
        user.getNickname(),
        user.getUsername(),
        user.getRole(),
        jwtUtil.generateAccessToken(user.getId(), user.getUsername()),
        jwtUtil.generateRefreshToken(user.getId(), user.getUsername())
    );
  }

  @Override
  public LoginRequestVO obtainTheCurrentUser(Long userId) {
    return userMapper.getUserInformation(userId);
  }

  @Override
  public LoginRequestVO refresh(RefreshRequestDTO refreshRequestDTO) {
    if (!jwtUtil.isRefreshToken(refreshRequestDTO.getRefreshToken())){
      throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }
    Long userId = jwtUtil.getUserId(refreshRequestDTO.getRefreshToken());
    User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
        .eq(User::getId, userId)
        .eq(User::getDeleted, DeleteFlag.NOT_DELETED)
    );
    if (ObjectUtil.isEmpty(user)){
      throw new BusinessException(ErrorCode.USER_NOT_FOUND);
    }
    if (user.getStatus().equals(UserStatus.LOCKED)){
      throw new BusinessException(ErrorCode.USER_DISABLED);
    }
    return new LoginRequestVO(
        user.getId(),
        user.getNickname(),
        user.getUsername(),
        user.getRole(),
        jwtUtil.generateAccessToken(user.getId(), user.getUsername()),
        refreshRequestDTO.getRefreshToken()
    );
  }

  /**
   * 用户信息分页查询
   * @param dto 分页查询参数
   * @return 分页查询结果
   */
  @Override
  public PageResult<UserPageVO> pageUsers(UserPageDTO dto) {
    Page<UserPageVO> userPageVOPage = new Page<>(dto.getPageNum(), dto.getPageSize());
    Page<UserPageVO> userVOPage = userMapper.selectUserPage(userPageVOPage, dto);
    return PageResult.of(userVOPage);
  }

  @Override
  public UserVO getByUserId(Long userId) {
    User user = userMapper.selectById(userId);
    if (ObjectUtil.isEmpty(user)){
      throw new BusinessException(ErrorCode.USER_NOT_FOUND);
    }
    if (user.getDeleted().equals(DeleteFlag.DELETED)){
      throw new BusinessException(ErrorCode.USER_NOT_FOUND);
    }
    return UserVO.toUserVO(user);
  }
}




