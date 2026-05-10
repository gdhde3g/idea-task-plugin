# FGZ Task Manager - IDEA任务管理插件

## 简介

FGZ Task Manager 是一款嵌入 IntelliJ IDEA 开发工具的轻量化任务管理插件，专注于开发者在编码过程中快速记录、管理开发需求（任务），实现"编码+任务管理"一体化，提升开发效率。

## 功能特性

### 核心功能
- **需求新增**: 支持手动添加开发需求，包含名称、描述、优先级、紧急程度、截止日期等信息
- **需求删除**: 支持单个删除和批量删除，删除前提供确认提示，避免误操作
- **优先级标注**: 支持高、中、低三个优先级级别，视觉上用不同颜色区分
- **紧急程度标注**: 支持紧急、一般、不紧急三个级别，与优先级联动展示
- **截止日期设置**: 支持设置截止日期，临近截止日期和已逾期需求会有视觉提醒
- **搜索功能**: 支持按需求名称和描述进行实时搜索筛选
- **排序功能**: 支持按截止日期升序或按优先级+紧急程度排序

### 视觉特性
- 高优先级用红色标识
- 中优先级用蓝色标识
- 低优先级用灰色标识
- 紧急用橙色标识
- 一般用黑色标识
- 不紧急用绿色标识
- 临近截止日期（剩余1天）用黄色标识
- 已逾期用红色标识并显示"已逾期"标签

### 数据持久化
- 需求数据本地持久化存储（JSON格式）
- IDEA重启后自动恢复数据
- 支持数据导出和导入

## 安装说明

### 方式一：从JetBrains Marketplace安装
1. 打开 IntelliJ IDEA
2. 进入 `Settings/Preferences` -> `Plugins`
3. 在 Marketplace 搜索 "FGZ Task Manager"
4. 点击 `Install` 安装
5. 重启 IDEA

### 方式二：手动安装
1. 下载插件包 `fgz-task-manager-1.0.0.jar`
2. 打开 IntelliJ IDEA
3. 进入 `Settings/Preferences` -> `Plugins`
4. 点击 `Install Plugin from Disk...`
5. 选择下载的插件包
6. 重启 IDEA

## 使用说明

### 打开插件面板
- **方式一**: 点击 IDEA 右侧边栏的任务图标
- **方式二**: 使用快捷键 `Ctrl + Shift + T`（可自定义）

### 新增需求
1. 点击面板顶部的 `+` 按钮
2. 在弹出的对话框中填写：
   - 需求名称（必填，不超过50字符）
   - 需求描述（可选）
   - 优先级（必填，高/中/低）
   - 紧急程度（必填，紧急/一般/不紧急）
   - 截止日期（可选）
3. 点击 `确认` 保存

### 删除需求
- **单个删除**: 选中需求后按 Delete 键，或使用上下文菜单
- **批量删除**: 按住 Ctrl 键多选，点击 `批量删除` 按钮

### 修改需求
- 直接点击需求卡片可查看完整描述
- 优先级和紧急程度支持直接点击修改（后续版本支持）

### 排序
- 点击 `排序: 截止日期` / `排序: 优先级` 按钮切换排序方式

### 搜索
- 在搜索框输入关键词，实时筛选匹配的需求

## 快捷键

| 快捷键 | 功能 |
| :--- | :--- |
| `Ctrl + Shift + T` | 打开/关闭任务管理面板 |

## 数据存储位置

需求数据存储在 IDEA 配置目录下：
- Windows: `C:\Users\<用户名>\.IntelliJIdea<版本>\config\fgz-task-manager\tasks.json`
- Mac: `~/Library/Application Support/JetBrains/IntelliJIdea<版本>/fgz-task-manager/tasks.json`
- Linux: `~/.config/JetBrains/IntelliJIdea<版本>/fgz-task-manager/tasks.json`

## 系统要求

- IntelliJ IDEA 2020.1 及以上版本
- Windows / Mac / Linux 操作系统

## 版本历史

- **v1.0.0**: 初始版本，支持需求管理核心功能

## 开发说明

### 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── com/fgz/taskmanager/
│   │       ├── action/          # 动作类
│   │       │   └── ToggleTaskPanelAction.java
│   │       ├── model/           # 数据模型
│   │       │   ├── Task.java
│   │       │   ├── TaskPriority.java
│   │       │   └── TaskUrgency.java
│   │       ├── storage/         # 数据存储
│   │       │   ├── TaskStorage.java
│   │       │   └── TaskStorageService.java
│   │       └── ui/              # UI组件
│   │           ├── TaskPanel.java
│   │           ├── TaskDialog.java
│   │           └── TaskManagerToolWindowFactory.java
│   └── resources/
│       ├── META-INF/
│       │   └── plugin.xml
│       └── icons/
│           └── task_icon.svg
└── pom.xml
```

### 构建项目

```bash
mvn clean package
```

构建产物位于 `target/fgz-task-manager-1.0.0.jar`

## 许可证

MIT License

## 联系方式

如有问题或建议，请联系：support@fgz.com