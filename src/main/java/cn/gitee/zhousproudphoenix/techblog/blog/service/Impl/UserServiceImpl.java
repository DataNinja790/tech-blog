package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.MessageMapper;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.MessageEntity;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.UserEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.UserMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MessageMapper messageMapper;

    /**
     * 根据登录名查询用户信息
     * @param username
     * @return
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
     * @param id
     * @return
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
     * 批量查询用户信息
     * @param ids
     * @return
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
}
