# 基于SpringBoot+Vue的在线课程学习平台设计与实现

**项目编号** `A-091`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-091，基于SpringBoot+Vue的在线课程学习平台设计与实现」。具体材料以回复为准。

## 项目简介

本项目旨在设计并实现一个集"讲义、视频、实验、练习题、弹幕互动、学习进度跟踪"于一体的综合性在线学习平台。平台参考B站（Bilibili）的视频交互体验，融合实时弹幕、视频内嵌测试题等创新功能，为学生提供沉浸式、个性化的学习体验。

为管理员提供视频、考试、课程、仪表盘、菜单、角色等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **学生（普通用户）**　注册登录后可浏览课程、观看视频、发送弹幕、完成练习等。
- **教师**　上传管理课程资源、设置视频关联测试题、查看学生学习数据。
- **管理员**　管理所有用户、课程、弹幕，拥有最高权限。
- 管理系统角色（管理员、教师、学生）。

#### 核心功能

**用户注册**

- **功能描述**　用户通过填写用户名、密码、邮箱等信息完成注册。
- **处理逻辑**　校验用户名唯一性、密码强度、邮箱格式。密码加密存储。

- **处理逻辑**　验证凭据，生成JWT Token，根据角色返回对应权限菜单。

- **功能描述**　学生浏览所有课程，支持按分类、关键词搜索和筛选。

- **测试题层**　当视频播放到关联测试题的时间点时，自动暂停并弹出答题面板。

- **弹幕密度**　弹幕过多时自动控制显示密度，防止遮挡视频。

**弹幕管理（管理员端）**

- **弹幕列表**　按视频筛选，展示弹幕内容、发送者、发送时间、视频时间点。
- **搜索筛选**　按关键词搜索弹幕内容，按视频/用户/时间范围筛选。

**测试题创建与管理（教师端）**

- **创建方式**　教师在视频管理页选择具体时间点，添加测试题。
- **管理操作**　添加、编辑、删除关联测试题。调整关联的时间点。

**测试题时间轴可视化（教师端）**

- **功能描述**　在视频进度条上可视化展示已关联测试题的时间点。
- **展示方式**　进度条上以特殊标记（如小圆点/图标）标注有测试题的时间节点。

**答题交互（学生端 — 视频内嵌）**

- **交互流程**　①视频自动暂停 → ②弹出答题面板（覆盖在视频上方）→ ③学生选择答案并提交 → ④判断正误 → ⑤正确则关闭面板、继续播放。错误则提示重新作答。
- **防跳过机制**　学生不可通过拖拽进度条跳过未完成的测试题时间点（进度条拖拽限制在已完成测试题的范围内）。
- **答题记录**　记录每次答题结果（选择的答案、是否正确、答题次数、用时）。

**学习进度记录**

- **视频观看进度**　记录每个视频的最后观看位置，支持继续播放。
- **章节完成状态**　标记已完成/未完成的章节（视频观看完毕+练习完成）。

**创新点总结**

- **视频内嵌测试题机制**　教师/管理员可在视频任意时间点（精确到秒）关联测试题，学生观看到该节点时必须完成答题才能继续观看，实现"学中测、测中学"的沉浸式学习体验。
- **实时弹幕互动系统**　基于WebSocket的实时弹幕功能，参考B站交互体验，增强学习过程中的互动性和趣味性，同时管理员可对弹幕进行全局管理。
- **学习进度智能跟踪**　多维度记录学习行为数据（观看进度、答题记录、练习成绩），通过数据可视化帮助学生和教师了解学习效果。

#### 系统设计

- **实时通信**　WebSocket（弹幕系统）。

**WebSocket弹幕架构**

使用ConcurrentHashMap管理视频房间。收到弹幕消息后同时广播给房间内所有用户和持久化到数据库。

## 界面截图

[![演示视频 00:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/01.jpg)
[![演示视频 00:20](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/02.jpg)

[![演示视频 00:23](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/03.jpg)
[![演示视频 01:20](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/04.jpg)

[![演示视频 02:01](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/05.jpg)
[![系统登录界面](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-091/10.jpg)

图片来自项目原始截图、演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-091」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
