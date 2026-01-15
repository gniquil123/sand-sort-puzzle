# Implementation Plan: Sand Sort Puzzle

## Overview

基于MVVM架构实现倒沙子益智游戏，使用Kotlin + Jetpack Compose开发Android应用。按照数据层→领域层→ViewModel层→UI层的顺序逐步实现。

## Tasks

- [x] 1. 项目初始化和基础配置
  - 创建Android项目，配置build.gradle
  - 设置minSdk=26, targetSdk=33
  - 添加Jetpack Compose、Navigation、Kotlin Serialization依赖
  - 配置AndroidManifest.xml（竖屏锁定）
  - _Requirements: 10.1, 10.2, 10.6_

- [x] 2. 数据模型实现
  - [x] 2.1 实现SandColor枚举和Bottle数据类
    - 实现SandColor枚举（8种颜色及十六进制值）
    - 实现Bottle数据类（layers、isEmpty、isFull、topColor、remainingCapacity、topConsecutiveCount、isCompleted）
    - _Requirements: 1.3, 1.4, 2.2_
  - [ ]* 2.2 编写Bottle属性测试
    - **Property 4: Victory Condition Correctness**
    - **Validates: Requirements 2.2**
  - [x] 2.3 实现GameState和PourAction数据类
    - 实现GameState（bottles、moveCount、selectedBottleIndex、hash、isWin）
    - 实现PourAction（fromIndex、toIndex、layerCount、color）
    - _Requirements: 1.10, 2.1, 2.2_
  - [x] 2.4 实现LevelConfig和GameProgress数据类
    - 实现LevelConfig（id、bottleCount、colorCount、initialState、optimalSteps、solution）
    - 实现GameProgress和CurrentLevelProgress
    - 实现SavedGameProgress序列化类
    - _Requirements: 3.1, 9.6_
  - [ ]* 2.5 编写序列化往返属性测试
    - **Property 9: Serialization Round-Trip**
    - **Validates: Requirements 9.6**

- [x] 3. 游戏引擎实现
  - [x] 3.1 实现GameEngine核心逻辑
    - 实现canPour()验证倒沙操作合法性
    - 实现pour()执行倒沙操作
    - 实现getValidMoves()获取所有合法操作
    - _Requirements: 1.3, 1.4, 1.5, 1.6, 1.10_
  - [ ]* 3.2 编写沙子守恒属性测试
    - **Property 1: Sand Conservation**
    - **Validates: Requirements 1.10**
  - [ ]* 3.3 编写倒沙验证属性测试
    - **Property 2: Pour Validation**
    - **Validates: Requirements 1.3, 1.4, 1.5, 1.6**
  - [ ]* 3.4 编写倒沙数量计算属性测试
    - **Property 10: Pour Amount Calculation**
    - **Validates: Requirements 1.4**

- [x] 4. Checkpoint - 核心逻辑验证
  - 确保所有属性测试通过，如有问题请询问用户

- [x] 5. 求解器实现
  - [x] 5.1 实现Solver IDA*算法
    - 实现启发式函数heuristic()
    - 实现IDA*搜索算法solve()
    - 实现超时处理和保底解法返回
    - _Requirements: 4.5, 4.6, 5.1, 5.4_
  - [ ]* 5.2 编写解法有效性属性测试
    - **Property 7: Solution Validity**
    - **Validates: Requirements 4.3**

- [x] 6. 关卡生成器实现
  - [x] 6.1 实现LevelGenerator
    - 实现createCompletedState()创建完成状态
    - 实现shuffle()逆向打乱
    - 实现generateLevel()生成关卡
    - _Requirements: 4.1, 4.2, 4.3, 4.4_
  - [ ]* 6.2 编写关卡颜色平衡属性测试
    - **Property 6: Level Color Balance**
    - **Validates: Requirements 3.5**
  - [x] 6.3 生成20个预设关卡数据
    - 使用LevelGenerator生成关卡
    - 验证每个关卡有解且难度递增
    - 硬编码到LevelData对象
    - _Requirements: 3.1, 3.4_

- [x] 7. 数据层实现
  - [x] 7.1 实现GameRepository
    - 实现loadProgress()加载进度
    - 实现saveProgress()保存进度
    - 实现saveLevelComplete()保存关卡完成
    - 实现unlockLevel()解锁关卡
    - _Requirements: 9.1, 9.2, 9.3, 9.7_
  - [x] 7.2 实现LevelRepository
    - 实现getLevel()获取关卡
    - 实现getAllLevels()获取所有关卡
    - _Requirements: 3.1_

- [x] 8. Checkpoint - 数据层验证
  - 确保Repository正确读写数据，如有问题请询问用户

- [x] 9. ViewModel层实现
  - [x] 9.1 实现GameViewModel
    - 实现loadLevel()加载关卡
    - 实现onBottleClick()处理点击
    - 实现executePour()执行倒沙
    - 实现undo()撤销操作
    - 实现reset()重置关卡
    - 实现getHint()获取提示
    - 实现onAnimationComplete()动画完成回调
    - _Requirements: 1.1-1.9, 2.1-2.9, 5.1-5.11, 6.1-6.6_
  - [ ]* 9.2 编写选择行为属性测试
    - **Property 3: Selection Behavior**
    - **Validates: Requirements 1.1, 1.2, 1.7**
  - [ ]* 9.3 编写撤销往返属性测试
    - **Property 8: Undo Round-Trip**
    - **Validates: Requirements 6.1**
  - [ ]* 9.4 编写星级计算属性测试
    - **Property 5: Star Rating Calculation**
    - **Validates: Requirements 2.6**
  - [x] 9.5 实现LevelSelectViewModel
    - 实现loadLevels()加载关卡列表
    - 实现toggleSound()切换音效
    - _Requirements: 3.2, 3.3, 8.5_

- [x] 10. 音效系统实现
  - [x] 10.1 实现AudioManager
    - 实现init()初始化SoundPool
    - 实现play()播放音效
    - 实现setEnabled()设置开关
    - 实现release()释放资源
    - _Requirements: 8.1-8.7_
  - [x] 10.2 添加音效资源文件
    - 添加pour.mp3（倒沙音效）
    - 添加win.mp3（胜利音效）
    - 添加error.mp3（错误音效）
    - 添加click.mp3（点击音效）
    - _Requirements: 8.1-8.4_

- [x] 11. Checkpoint - 业务逻辑验证
  - 确保ViewModel和音效系统正常工作，如有问题请询问用户

- [x] 12. UI主题和颜色配置
  - [x] 12.1 实现GameColors和SandSortTheme
    - 定义所有颜色常量
    - 定义沙子颜色映射
    - 实现SandSortTheme Composable
    - _Requirements: 7.2_

- [x] 13. 核心UI组件实现
  - [x] 13.1 实现BottleView组件
    - 实现瓶子绘制（Canvas）
    - 实现沙子层显示
    - 实现选中状态动画（上移8dp）
    - 实现提示高亮边框
    - 实现完成星星图标
    - _Requirements: 7.1, 7.7_
  - [x] 13.2 实现BottleGrid组件
    - 实现网格布局（每行4个）
    - 实现瓶子间距（16dp）
    - _Requirements: 7.1_
  - [x] 13.3 实现动画组件
    - 实现PourAnimation（300ms倒沙动画）
    - 实现UndoAnimation（200ms逆向动画）
    - 实现ShakeAnimation（100ms震动动画）
    - _Requirements: 7.3, 6.6, 1.5_

- [x] 14. 游戏界面实现
  - [x] 14.1 实现GameScreen
    - 实现顶部栏（返回、关卡标题、步数）
    - 实现瓶子区域
    - 实现底部操作栏（撤销、重置、提示）
    - _Requirements: 7.5, 7.6_
  - [x] 14.2 实现VictoryDialog
    - 显示完成步数、最优步数、星级
    - 显示"返回关卡选择"和"下一关"按钮
    - _Requirements: 2.3, 2.4, 2.7, 2.8_
  - [x] 14.3 实现NoSolutionDialog
    - 显示无解提示
    - 提供撤销和重置快捷按钮
    - _Requirements: 5.6_
  - [x] 14.4 实现ResetConfirmDialog
    - 显示重置确认对话框
    - _Requirements: 6.4_

- [x] 15. 关卡选择界面实现
  - [x] 15.1 实现MainScreen
    - 显示游戏标题
    - 显示"继续游戏"按钮（如有进度）
    - 显示"选择关卡"按钮
    - _Requirements: 9.3_
  - [x] 15.2 实现LevelSelectScreen
    - 实现5×4关卡网格
    - 实现LevelButton（显示关卡号、星级、锁定状态）
    - 实现音效开关
    - _Requirements: 3.2, 3.3, 9.5_

- [x] 16. 新手教程实现
  - [x] 16.1 实现TutorialOverlay
    - 实现半透明遮罩
    - 实现箭头指示
    - 实现3步教程流程
    - 实现跳过按钮
    - _Requirements: 7.8, 7.9, 7.10_

- [x] 17. 导航和应用入口
  - [x] 17.1 实现AppNavigation
    - 配置NavHost和路由
    - 实现页面间导航
    - _Requirements: 3.2_
  - [x] 17.2 实现SandSortApplication和MainActivity
    - 初始化Repository和AudioManager
    - 设置Compose内容
    - _Requirements: 10.1, 10.4_

- [x] 18. Checkpoint - UI集成验证
  - 确保所有UI组件正常显示和交互，如有问题请询问用户

- [x] 19. 最终集成和优化
  - [x] 19.1 性能优化
    - 确保60fps帧率
    - 优化动画性能
    - _Requirements: 10.5_
  - [x] 19.2 APK构建和测试
    - 构建Release APK
    - 验证APK大小不超过10MB
    - 在Android 13设备上测试
    - _Requirements: 10.3, 10.4_

- [x] 20. Final Checkpoint - 完整功能验证
  - 确保所有功能正常工作，所有测试通过，如有问题请询问用户

## Notes

- 任务标记 `*` 的为可选测试任务，可跳过以加快MVP开发
- 每个Checkpoint用于验证阶段性成果
- 属性测试使用Kotest框架
- 音效资源需要单独准备或使用占位文件
