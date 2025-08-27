package com.secmon.secmonnotice.user.controller;

import com.secmon.secmonnotice.user.service.IWxUserService;
import com.secmon.secmonnotice.user.entity.WxUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.secmon.secmonnotice.common.Result;
import java.util.List;

    import org.springframework.web.bind.annotation.RestController;

/**
* @author
* @since 2025-08-09
*/
@Api(tags = "系统用户表管理")
@RestController
@RequestMapping("/user/wxUser")
    public class WxUserController {

    @Autowired
    private IWxUserService iWxUserService;

    /**
    * 新增
    */
    @ApiOperation(value = "新增系统用户表", notes = "添加一条新的系统用户表记录")
    @PostMapping
    public Result save(@ApiParam(value = "系统用户表实体对象", required = true)
                        @RequestBody WxUser entity) {
        return iWxUserService.save(entity);
    }

    /**
    * 修改
    */
    @ApiOperation(value = "修改系统用户表", notes = "根据ID更新系统用户表信息")
    @PutMapping
    public Result update(@ApiParam(value = "系统用户表实体对象（需包含ID）", required = true)
                            @RequestBody WxUser entity) {
        return Result.success(iWxUserService.updateById(entity));
    }

    /**
    * 删除
    */
    @ApiOperation(value = "删除系统用户表", notes = "根据ID删除系统用户表")
    @DeleteMapping("/{id}")
    public Result delete(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxUserService.removeById(id));
    }

    /**
    * 单条查询
    */
    @ApiOperation(value = "查询单条系统用户表", notes = "根据ID查询系统用户表详情")
    @GetMapping("/{id}")
    public Result getById(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxUserService.getById(id));
    }

    /**
     * 单条查询
     */
    @ApiOperation(value = "根据userid查询信息", notes = "根据userid查询信息")
    @GetMapping("/loginUser/{userId}")
    public Result getLoginUserId(@ApiParam(value = "主键ID", required = true)
                          @PathVariable Long userId) {
        WxUser user = new WxUser();
        user.setUserId(userId.intValue());
        return Result.success(iWxUserService.selectUser(user));
    }

    /**
    * 全部查询
    */
    @ApiOperation(value = "查询全部系统用户表", notes = "获取所有系统用户表列表")
    @GetMapping
    public Result list() {
        return Result.success(iWxUserService.list());
    }



    /**
     * 查询用户会员
     */
    @ApiOperation(value = "查询用户会员", notes = "查询用户会员")
    @GetMapping("/vipUser/{userId}")
    public Result vipUser(@ApiParam(value = "主键ID", required = true)
                                 @PathVariable Long userId) {
        WxUser user = new WxUser();
        user.setUserId(userId.intValue());
        return Result.success(iWxUserService.vipUser(user));
    }
}

