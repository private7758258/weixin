package com.secmon.secmonnotice.notice.controller;

import com.secmon.secmonnotice.notice.service.IWxNotificationConfigService;
import com.secmon.secmonnotice.notice.entity.WxNotificationConfig;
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
* @since 2025-08-20
*/
@Api(tags = "用户通知设置管理")
@RestController
@RequestMapping("/notice/noticeConfig")
    public class WxNotificationConfigController {

    @Autowired
    private IWxNotificationConfigService iWxNotificationConfigService;

    /**
    * 新增
    */
    @ApiOperation(value = "新增用户通知设置", notes = "添加一条新的用户通知设置记录")
    @PostMapping
    public Result save(@ApiParam(value = "用户通知设置实体对象", required = true)
                        @RequestBody WxNotificationConfig entity) {
        return Result.success(iWxNotificationConfigService.save(entity));
    }

    /**
    * 修改
    */
    @ApiOperation(value = "修改用户通知设置", notes = "根据ID更新用户通知设置信息")
    @PutMapping
    public Result update(@ApiParam(value = "用户通知设置实体对象（需包含ID）", required = true)
                            @RequestBody WxNotificationConfig entity) {
        return Result.success(iWxNotificationConfigService.updateById(entity));
    }

    /**
    * 删除
    */
    @ApiOperation(value = "删除用户通知设置", notes = "根据ID删除用户通知设置")
    @DeleteMapping("/{id}")
    public Result delete(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxNotificationConfigService.removeById(id));
    }

    /**
    * 单条查询
    */
    @ApiOperation(value = "查询单条用户通知设置", notes = "根据ID查询用户通知设置详情")
    @GetMapping("/{id}")
    public Result getById(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxNotificationConfigService.getById(id));
    }

    /**
     * 单条查询
     */
    @ApiOperation(value = "查询单条用户通知设置", notes = "根据ID查询用户通知设置详情")
    @GetMapping("/getByOne")
    public Result getByOne() {
        return Result.success(iWxNotificationConfigService.getByOne());
    }

    /**
    * 全部查询
    */
    @ApiOperation(value = "查询全部用户通知设置", notes = "获取所有用户通知设置列表")
    @GetMapping
    public Result list() {
        return Result.success(iWxNotificationConfigService.list());
    }
}

