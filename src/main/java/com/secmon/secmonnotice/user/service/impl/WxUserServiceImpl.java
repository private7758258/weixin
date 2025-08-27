package com.secmon.secmonnotice.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.secmon.secmonnotice.common.Result;
import com.secmon.secmonnotice.user.entity.WxUser;
import com.secmon.secmonnotice.user.mapper.WxUserMapper;
import com.secmon.secmonnotice.user.service.IWxUserService;
import com.secmon.secmonnotice.utils.hash.AES128Util;
import com.secmon.secmonnotice.utils.jwt.JWTUtils;
import com.secmon.secmonnotice.utils.phone.PhoneValidator;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import javax.transaction.Transactional;
import javax.xml.crypto.Data;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

/**
* @author
* @since 2025-08-09
*/
@Service
public class WxUserServiceImpl   implements IWxUserService  {

   @Resource
   private WxUserMapper wxUserMapper;

   /**
   * 新增记录
   *
   * @param entity 实体对象
   * @return 是否成功
   */
   @Override
   @Transactional
   public Result save(WxUser entity) {
       //校验电话号码
       boolean validChinaMobile = PhoneValidator.isValidChinaMobile(entity.getPhone());
       if (!validChinaMobile){
           return Result.error(500,"手机号码格式错误");
       }
       //查询是否存在
       WxUser wxUser = this.wxUserMapper.selectBy(entity);
       if (!ObjectUtils.isEmpty(wxUser)){
           return Result.error(500,"用户已存在");
       }
       entity.setCreateTime(LocalDateTime.now());
       try {
           entity.setPasswordHash(AES128Util.encrypt(entity.getPasswordHash(),PhoneValidator.get16Byte(entity.getPhone())));
       } catch (Exception e) {
           e.printStackTrace();
       }
       if (wxUserMapper.insert(entity) > 0){
           return Result.success("注册成功");
       }
       return Result.error(500,"新增失败");
   }

   /**
   * 根据ID修改
   *
   * @param entity 实体对象（含ID）
   * @return 是否成功
   */
   @Override
   public boolean updateById(WxUser entity) {
     return wxUserMapper.updateById(entity) > 0;
   }

   /**
   * 根据ID删除
   *
   * @param id 主键ID
   * @return 是否成功
   */
   @Override
   public boolean removeById(Long id) {
     return wxUserMapper.deleteById(id) > 0;
   }

   /**
   * 根据ID查询
   *
   * @param id 主键ID
   * @return 实体对象
   */
   @Override
   public WxUser getById(Long id) {
     return wxUserMapper.selectById(id);
   }

   /**
   * 查询所有记录
   *
   * @return 实体列表
   */
   @Override
   public List<WxUser> list() {
     return wxUserMapper.selectList();
   }

    @Override
    public WxUser selectByTellAndPassword(String phone, String passwordHash,String openid)  throws Exception{

        WxUser entity = new WxUser();
        entity.setPhone(phone);
        entity.setUsername(phone);
        WxUser wxUser = wxUserMapper.selectBy(entity);
        String password="";
        if (ObjectUtils.isEmpty(wxUser)){
            wxUser = new WxUser();
            wxUser.setPhone(phone);
            wxUser.setUsername(phone);
            wxUser.setRole(4);
            wxUser.setIsVip(0);
            wxUser.setVipLevel(0);
            wxUser.setOpenid(openid);
            password = AES128Util.encrypt(entity.getPhone(),PhoneValidator.get16Byte(entity.getPhone()));
            wxUser.setPasswordHash(password);
            wxUser.setCreateTime(LocalDateTime.now());
            int insert = wxUserMapper.insert(wxUser);
            System.out.println(insert);
        }
        return wxUser;
    }

    @Override
    public WxUser selectUser(WxUser wxUser) {
        return wxUserMapper.selectBy(wxUser);
    }

    @Override
    public WxUser vipUser(WxUser user) {
        return  wxUserMapper.vipUser(user);
    }
}

