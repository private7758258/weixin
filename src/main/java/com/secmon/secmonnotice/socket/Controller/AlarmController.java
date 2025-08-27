package com.secmon.secmonnotice.socket.Controller;

import com.secmon.secmonnotice.config.socket.AlarmWebSocketHandler;
import com.secmon.secmonnotice.socket.entity.AlarmMessage;
import com.secmon.secmonnotice.socket.service.WxMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

/**
 * 告警控制器，处理告警相关请求
 */
@RestController
public class AlarmController {

    @Autowired
    private WxMessageService wxMessageService;

    /**
     * 触发告警接口
     */
    @PostMapping("/trigger-alarm")
    public ResponseEntity<Map<String, Object>> triggerAlarm(@RequestBody AlarmMessage alarmMessage) {
        Map<String, Object> response = new HashMap<>();

        // 验证参数
        if (alarmMessage.getOpenid() == null || alarmMessage.getOpenid().isEmpty() ||
            alarmMessage.getContent() == null || alarmMessage.getContent().isEmpty()) {
            response.put("code", 400);
            response.put("msg", "缺少openid或告警内容");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        try {
            // 1. 通过WebSocket推送告警
            boolean wsSuccess = AlarmWebSocketHandler.sendAlarmMessage(
                alarmMessage.getOpenid(),
                alarmMessage.getContent()
            );

            // 2. 通过订阅消息推送告警
            boolean subscribeSuccess = wxMessageService.sendSubscribeMessage(
                alarmMessage.getOpenid(),
                alarmMessage.getContent()
            );

            response.put("code", 200);
            response.put("msg", "告警触发请求已处理");
            response.put("wsSuccess", wsSuccess);
            response.put("subscribeSuccess", subscribeSuccess);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "处理告警请求失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
