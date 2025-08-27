package com.secmon.secmonnotice.login;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.secmon.secmonnotice.common.Result;
import com.secmon.secmonnotice.user.entity.WxUser;
import com.secmon.secmonnotice.user.service.IWxUserService;
import com.secmon.secmonnotice.utils.hash.AES128Util;
import com.secmon.secmonnotice.utils.jwt.JWTUtils;
import com.secmon.secmonnotice.utils.phone.PhoneValidator;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author
 * @since 2025-08-05
 */
@Api(tags = "微信用户登录注册")
@RestController
@RequestMapping("/wx")
public class WxLoginUser {

    @Autowired
    private IWxUserService iWxUserService;

    @Resource
    private WxPhoneService wxPhoneService;

    /**
     * 登录
     */
    @ApiOperation(value = "微信用户登录", notes = "登录")
    @RequestMapping("/login")
    public Result login(@ApiParam(value = "用户实体对象", required = true)
                        @RequestBody WxUser entity) {

        // 解密手机号
        try {
            // 调用服务获取手机号
            Map<String, String> userMap = wxPhoneService.getPhoneAndOpenId(entity.getWxLoginCode(), entity.getPhoneCode());
            //检验是否存在用户、不存在则注册
            WxUser  user  = iWxUserService.selectByTellAndPassword(userMap.get("phoneNumber"), userMap.get("phoneNumber"),userMap.get("openid"));
            if (!ObjectUtils.isEmpty(user) && !ObjectUtils.isEmpty(user.getUserId())){
                Map<String, String> map = new HashMap<>();
                map.put("phone", userMap.get("phoneNumber"));
                map.put("userId", user.getUserId()+"");
                map.put("password",  AES128Util.encrypt(userMap.get("phoneNumber"), PhoneValidator.get16Byte(userMap.get("phoneNumber"))));
                String token = JWTUtils.getToken(map);
                Map<String, Object> tokenMap = new HashMap<>();
                tokenMap.put("token", token);
                tokenMap.put("userId", map.get("userId"));
                tokenMap.put("openid", userMap.get("openid"));
                tokenMap.put("phone",userMap.get("phoneNumber"));
                tokenMap.put("userInfo", user);
                return Result.success(tokenMap);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error(500, "用户名或密码错误");
    }



    /**
     * 新增
     */
    @ApiOperation(value = "微信用户注册", notes = "注册")
    @RequestMapping("/register")
    public Result register(@ApiParam(value = "用户实体对象", required = true)
                        @RequestBody WxUser entity) {
        return iWxUserService.save(entity);
    }
}
