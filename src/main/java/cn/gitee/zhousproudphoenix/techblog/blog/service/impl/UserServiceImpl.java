package cn.gitee.zhousproudphoenix.techblog.blog.service.impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.UserEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.UserMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    /**
     * 根据登录名查询用户信息
     * @param username  用户登录名称（管理员）
     * @return          用户信息
     */
    @Override
    public UserAdminDTO getUserByUsername(String username) {
        // 根据登录名查询用户信息
        UserEntity user = userMapper.selectByUsername(username);

        // 用户不存在
        if (user == null) return null;

        // 封装用户信息并返回
        return UserAdminDTO.builder().
                id(user.getId()).
                username(username).
                password(user.getPassword()).
                nickname(user.getNickname()).
                avatar(user.getAvatar()).
                role(user.getRole()).
                build();
    }

    /**
     * 根据用户id查询用户信息
     * @param id 用户id
     * @return   用户信息
     */
    @Override
    public UserBaseDTO getUserById(Long id) {
        // 根据用户id查询用户信息
        UserEntity user = userMapper.selectById(id);
        // 封装用户信息并返回
        return UserBaseDTO.builder().
                id(user.getId()).
                nickname(user.getNickname()).
                avatar(user.getAvatar()).
                role(user.getRole()).
                build();
    }

    /**
     * 批量查询用户的基础信息
     * @param ids   用户id列表
     * @return      用户信息
     */
    @Override
    public Map<Long, UserBaseDTO> getUsersById(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return null;
        List<UserEntity> userEntityList = userMapper.selectByIds(ids);
        Map<Long, UserBaseDTO> userBaseDTOMap = new HashMap<>();
        for (UserEntity userEntity : userEntityList) {
            UserBaseDTO userBaseDTO = UserBaseDTO.builder()
                    .nickname(userEntity.getNickname())
                    .avatar(userEntity.getAvatar())
                    .build();
            userBaseDTOMap.put(userEntity.getId(), userBaseDTO);
        }
        return userBaseDTOMap;
    }

    /**
     * 根据第三方登录获取的用户信息保存数据
     * @param openId    用户的第三方id
     * @param nickname  用户昵称
     * @param avatar    用户头像
     * @param loginType 登录类型
     * @return          保存成功后的用户主键id
     */
    @Transactional(rollbackFor = Exception.class)
    public Long saveUserInfo(String openId, String nickname, String avatar, Integer loginType) {
        // 尝试获取当前用户的id，判断当前用户是否登录过
        Long userId = null;
        if (openId != null) {
            userId = userMapper.selectByOpenId(openId);
        }
        UserEntity userEntity = new UserEntity();
        // 用户昵称
        userEntity.setNickname(nickname);
        // 用户头像
        userEntity.setAvatar(avatar);
        // 登录时间
        userEntity.setLastLoginTime(LocalDateTime.now());
        if (userId == null) {
            // 登录类型
            userEntity.setLoginType(loginType);
            // 用户权限
            userEntity.setRole(LoginConstant.ROLE_USER);
            // 第三方登录的openId
            userEntity.setOpenId(openId);
            log.info("插入新的第三方登录用户，用户信息是：{}", userEntity);
            // 当前用户是第一次登录，记录当前用户信息
            userMapper.insertUser(userEntity);
            userId = userEntity.getId();
        }
        else {
            // 更新当前用户信息
            log.info("登录过的第三方用户，用户信息是：{}", userEntity);
            userEntity.setId(userId);
            userMapper.updateUser(userEntity);
        }
        return userId;
    }
}
