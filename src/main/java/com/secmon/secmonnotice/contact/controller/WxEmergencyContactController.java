package com.secmon.secmonnotice.contact.controller;

import com.secmon.secmonnotice.contact.service.IWxEmergencyContactService;
import com.secmon.secmonnotice.contact.entity.WxEmergencyContact;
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
* @since 2025-08-19
*/
@Api(tags = "微信用户紧急联系人表管理")
@RestController
@RequestMapping("/contact/emergencyContact")
    public class WxEmergencyContactController {

    @Autowired
    private IWxEmergencyContactService iWxEmergencyContactService;

    /**
    * 新增
    */
    @ApiOperation(value = "新增微信用户紧急联系人表", notes = "添加一条新的微信用户紧急联系人表记录")
    @PostMapping
    public Result save(@ApiParam(value = "微信用户紧急联系人表实体对象", required = true)
                        @RequestBody WxEmergencyContact entity) {
        return Result.success(iWxEmergencyContactService.save(entity));
    }

    /**
    * 修改
    */
    @ApiOperation(value = "修改微信用户紧急联系人表", notes = "根据ID更新微信用户紧急联系人表信息")
    @PutMapping
    public Result update(@ApiParam(value = "微信用户紧急联系人表实体对象（需包含ID）", required = true)
                            @RequestBody WxEmergencyContact entity) {
        return Result.success(iWxEmergencyContactService.updateById(entity));
    }

    /**
     * 批量修改
     */
    @ApiOperation(value = "修改微信用户紧急联系人表", notes = "根据ID更新微信用户紧急联系人表信息")
    @PutMapping("/putContactList")
    public Result putContactList(@ApiParam(value = "微信用户紧急联系人表实体对象（需包含ID）", required = true)
                         @RequestBody List<WxEmergencyContact> contacts) {
        return Result.success(iWxEmergencyContactService.updateList(contacts));
    }


    /**
    * 删除
    */
    @ApiOperation(value = "删除微信用户紧急联系人表", notes = "根据ID删除微信用户紧急联系人表")
    @DeleteMapping("/{id}")
    public Result delete(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxEmergencyContactService.removeById(id));
    }

    /**
    * 单条查询
    */
    @ApiOperation(value = "查询单条微信用户紧急联系人表", notes = "根据ID查询微信用户紧急联系人表详情")
    @GetMapping("/getById/{id}")
    public Result getById(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxEmergencyContactService.getById(id));
    }

    /**
    * 全部查询
    */
    @ApiOperation(value = "查询全部微信用户紧急联系人表", notes = "获取所有微信用户紧急联系人表列表")
    @GetMapping
    public Result list() {
        return Result.success(iWxEmergencyContactService.list());
    }
}

