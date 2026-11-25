package com.onlinelearning.websocket;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.onlinelearning.entity.Danmaku;
import com.onlinelearning.mapper.DanmakuMapper;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * 弹幕WebSocket服务端
 * 实现视频弹幕的实时推送功能
 * 每个视频房间维护一组WebSocket连接，实现房间内广播
 */
@ServerEndpoint("/ws/danmaku/{videoId}")
@Component
public class DanmakuWebSocket implements ApplicationContextAware {

    /** Spring 上下文（静态，供所有实例使用） */
    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext ctx) throws BeansException {
        applicationContext = ctx;
    }

    /** 存储每个视频房间的WebSocket连接集合 */
    private static final ConcurrentHashMap<String, CopyOnWriteArraySet<DanmakuWebSocket>> rooms
            = new ConcurrentHashMap<>();

    /** 当前连接的Session */
    private Session session;

    /** 当前连接所在的视频房间ID */
    private String videoId;

    /**
     * 连接建立时触发
     * 将新连接加入对应视频房间
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("videoId") String videoId) {
        this.session = session;
        this.videoId = videoId;

        // 获取或创建视频房间
        CopyOnWriteArraySet<DanmakuWebSocket> room = rooms.computeIfAbsent(
                videoId, k -> new CopyOnWriteArraySet<>());
        room.add(this);

        System.out.println("弹幕WebSocket连接建立 - 视频ID: " + videoId + "，当前房间人数: " + room.size());
    }

    /**
     * 连接关闭时触发
     * 将连接从视频房间中移除
     */
    @OnClose
    public void onClose() {
        CopyOnWriteArraySet<DanmakuWebSocket> room = rooms.get(videoId);
        if (room != null) {
            room.remove(this);
            if (room.isEmpty()) {
                rooms.remove(videoId);
            }
        }
        System.out.println("弹幕WebSocket连接关闭 - 视频ID: " + videoId);
    }

    /**
     * 收到客户端消息时触发
     * 将弹幕消息广播给同一视频房间的所有用户，并持久化到数据库
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println("收到弹幕消息 - 视频ID: " + videoId + "，内容: " + message);
        // 持久化弹幕到数据库
        try {
            JSONObject json = JSON.parseObject(message);
            Danmaku danmaku = new Danmaku();
            danmaku.setVideoId(json.getLong("videoId"));
            danmaku.setUserId(json.getLong("userId"));
            danmaku.setContent(json.getString("content"));
            danmaku.setVideoTime(json.getDouble("videoTime"));
            danmaku.setColor(json.getString("color"));
            DanmakuMapper danmakuMapper = applicationContext.getBean(DanmakuMapper.class);
            danmakuMapper.insert(danmaku);
        } catch (Exception e) {
            System.err.println("弹幕持久化失败: " + e.getMessage());
        }
        // 向同一视频房间的所有客户端广播弹幕
        broadcastToRoom(videoId, message);
    }

    /**
     * 连接错误时触发
     */
    @OnError
    public void onError(Session session, Throwable error) {
        System.err.println("弹幕WebSocket错误 - 视频ID: " + videoId);
        error.printStackTrace();
    }

    /**
     * 向指定视频房间广播消息
     * @param videoId 视频ID
     * @param message 消息内容
     */
    public static void broadcastToRoom(String videoId, String message) {
        CopyOnWriteArraySet<DanmakuWebSocket> room = rooms.get(videoId);
        if (room != null) {
            for (DanmakuWebSocket ws : room) {
                try {
                    ws.session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
