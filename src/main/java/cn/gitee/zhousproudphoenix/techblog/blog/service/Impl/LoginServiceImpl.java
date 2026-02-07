package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.LoginAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.entity.UserEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.UserMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.LoginVO;
import cn.gitee.zhousproudphoenix.techblog.common.exception.LoginFailedException;
import cn.gitee.zhousproudphoenix.techblog.common.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant.LOGIN_ERROR_NICKNAME;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant.LOGIN_ERROR_PASSWORD;

@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 管理员登录
     * @param loginAdminDTO
     * @return 昵称，头像，权限
     * @throws LoginFailedException
     */
    @Override
    public LoginVO loginAdmin(LoginAdminDTO loginAdminDTO) throws LoginFailedException {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        UserEntity userEntity =  userMapper.selectByNickname(loginAdminDTO);

        // 判断用户名 密码是否正确
        if (userEntity == null) {
            // 不存在这个管理员，抛登录失败异常（用户名错误）
            throw new LoginFailedException(LOGIN_ERROR_NICKNAME);
        }
        else if (!passwordEncoder.matches(loginAdminDTO.getPassword(), userEntity.getPassword())) {
            // 密码错误，抛登录失败异常（密码错误）
            throw new LoginFailedException(LOGIN_ERROR_PASSWORD);
        }

        // 更新最新登录时间
        userMapper.updateLoginTime(userEntity.getId());

        // 生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", userEntity.getId());
        claims.put("loginType", loginAdminDTO.getLoginType());
        String jwt = jwtUtils.generateJwt(claims);

        // 封装返回的信息
        LoginVO loginVO = new LoginVO();
        loginVO.setNickname(loginAdminDTO.getNickname());
        loginVO.setAvatar(userEntity.getAvatar());
        loginVO.setRole(userEntity.getRole());
        loginVO.setJwt(jwt);
        return loginVO;
    }
}
