package com.secmon.secmonnotice.IpBlacklist.controller;

import com.secmon.secmonnotice.IpBlacklist.service.IpBlacklistService;
import com.secmon.secmonnotice.common.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
* @author
* @since 2025-08-07
*/
@Api(tags = "监控设备表管理")
@RestController
@RequestMapping("/ip/wxIp")
public class WxIpAddressController {

    @Autowired
    private IpBlacklistService ipBlacklistService;

    /**
     * 清楚缓存封禁的ip
     */
    @ApiOperation(value = "清楚缓存封禁的ip", notes = "清楚缓存封禁的ip")
    @GetMapping("/{ip}")
    public Result getById(@ApiParam(value = "ip", required = true)
                          @PathVariable String ip) {
        ipBlacklistService.removeFromBlacklist(ip);
        return Result.success("清除成功");
    }

}

