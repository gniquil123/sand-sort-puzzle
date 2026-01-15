# Requirements Document

## Introduction

倒沙子益智游戏（Sand Sort Puzzle）是一款Android平台的休闲益智游戏。玩家需要将不同瓶子中的彩色沙子进行排序，使每个瓶子只包含单一颜色的沙子或保持空瓶状态。游戏需要保证每个关卡都有解，并提供解法提示功能。

## Glossary

- **Bottle（瓶子）**: 容器，固定容纳4层沙子
- **Sand_Layer（沙子层）**: 瓶子中的一层沙子，具有特定颜色
- **Source_Bottle（源瓶子）**: 玩家选中的要倒出沙子的瓶子
- **Target_Bottle（目标瓶子）**: 玩家选中的要接收沙子的瓶子
- **Pour_Action（倒沙动作）**: 将Source_Bottle顶部连续同色沙子倒入Target_Bottle的原子操作
- **Level（关卡）**: 游戏的一个阶段，包含特定数量和配置的瓶子
- **Solution（解法）**: 从当前状态到完成状态的一系列Pour_Action，最优解为步数最少的解法
- **Game_State（游戏状态）**: 当前所有瓶子中沙子配置的不可变快照
- **Solver（求解器）**: 使用IDA*算法计算关卡解法的模块
- **Completed_Bottle（完成瓶）**: 瓶子满（4层）且只有单一颜色，或瓶子为空
- **Shuffle_Steps（打乱步数）**: 从完成状态逆向操作的次数
- **Color_Count（颜色数）**: 关卡中使用的不同沙子颜色数量，等于(瓶子数-2)
- **Interaction_Lock（交互锁）**: 动画播放期间禁止用户输入的状态

## Requirements

### Requirement 1: 核心游戏机制

**User Story:** 作为玩家，我想要将沙子从一个瓶子倒入另一个瓶子，以便将相同颜色的沙子归类到同一个瓶子中。

#### Acceptance Criteria

1. WHEN 玩家点击一个非空Bottle且Interaction_Lock未激活 THEN THE Game_System SHALL 将该Bottle设为Source_Bottle，高亮显示并向上移动8dp表示选中
2. WHEN 玩家点击空Bottle作为Source_Bottle THEN THE Game_System SHALL 忽略该操作
3. WHEN Source_Bottle已选中且玩家点击空的Target_Bottle THEN THE Game_System SHALL 激活Interaction_Lock，执行Pour_Action，将Source_Bottle顶部连续相同颜色的沙子全部倒入Target_Bottle（最多4层）
4. WHEN Source_Bottle已选中且玩家点击非空Target_Bottle且Target_Bottle顶部颜色与Source_Bottle顶部颜色相同且Target_Bottle未满 THEN THE Game_System SHALL 激活Interaction_Lock，执行Pour_Action，倒入数量为min(Source_Bottle连续同色层数, Target_Bottle剩余容量)
5. WHEN Source_Bottle已选中且玩家点击已满的Target_Bottle（4层） THEN THE Game_System SHALL 拒绝操作，播放错误提示音，Target_Bottle短暂左右震动动画（100ms）
6. WHEN Source_Bottle已选中且玩家点击非空Target_Bottle且顶部颜色不同 THEN THE Game_System SHALL 拒绝操作，播放错误提示音
7. WHEN 玩家再次点击已选中的Source_Bottle THEN THE Game_System SHALL 取消选中状态，Bottle恢复原位
8. WHEN Source_Bottle已选中且玩家点击Source_Bottle自身作为Target_Bottle THEN THE Game_System SHALL 取消选中状态（等同于AC7）
9. WHEN Pour_Action执行完成 THEN THE Game_System SHALL 播放300ms倒沙动画，动画结束后释放Interaction_Lock，然后立即检查胜利条件
10. FOR ALL Pour_Action THE Game_System SHALL 保证沙子总量守恒（倒出层数=倒入层数）

### Requirement 2: 胜利条件判定

**User Story:** 作为玩家，我想要知道何时完成关卡，以便获得成就感并进入下一关。

#### Acceptance Criteria

1. WHEN Pour_Action动画结束且Interaction_Lock释放后 THEN THE Game_System SHALL 立即检查所有Bottle是否为Completed_Bottle
2. WHEN 所有Bottle都是Completed_Bottle（空瓶或满4层且单一颜色） THEN THE Game_System SHALL 判定关卡完成，激活Interaction_Lock防止后续操作
3. WHEN 关卡完成 THEN THE Game_System SHALL 播放1秒胜利动画（烟花效果）和胜利音效
4. WHEN 关卡完成 THEN THE Game_System SHALL 显示结算界面：完成步数、最优步数、星级评价（1-3星）、是否使用提示
5. WHEN 关卡完成 THEN THE Game_System SHALL 解锁下一关卡（如果存在）并立即保存进度
6. THE Game_System SHALL 根据步数评定星级：步数≤最优步数为3星，≤最优×1.5为2星，其他为1星
7. THE UI_System SHALL 在结算界面显示"返回关卡选择"和"下一关"按钮
8. IF 当前关卡为最后一关（第20关） THEN THE UI_System SHALL 显示"恭喜通关全部关卡！"信息，隐藏"下一关"按钮
9. THE Game_System SHALL 仅统计玩家实际执行的Pour_Action为有效步数，撤销时步数-1，重置时步数归零，使用提示不计入步数

### Requirement 3: 关卡系统

**User Story:** 作为玩家，我想要有多个难度递增的关卡，以便持续获得挑战和乐趣。

#### Acceptance Criteria

1. THE Level_System SHALL 提供20个预设关卡，每个关卡在应用构建时预计算并硬编码最优解法
2. WHEN 游戏启动 THEN THE Level_System SHALL 显示关卡选择界面，以5×4网格形式展示所有关卡
3. WHILE 关卡未解锁 THEN THE Level_System SHALL 显示锁定图标（灰色），禁止点击进入
4. THE Level_System SHALL 按以下规则设计关卡难度：
   - 关卡1-5：4个瓶子（2个空瓶），2种颜色，最优解5-8步
   - 关卡6-10：5个瓶子（2个空瓶），3种颜色，最优解8-12步
   - 关卡11-15：6个瓶子（2个空瓶），4种颜色，最优解12-18步
   - 关卡16-20：7个瓶子（2个空瓶），5种颜色，最优解18-25步
5. FOR ALL 关卡 THE Level_System SHALL 确保颜色总层数 = 颜色数 × 4（每种颜色恰好填满一个瓶子）
6. THE Level_System SHALL 第1关默认解锁，其他关卡需完成前一关才能解锁

### Requirement 4: 关卡生成与可解性保证

**User Story:** 作为玩家，我想要每个关卡都是可解的，以便不会遇到无解的死局。

#### Acceptance Criteria

1. THE Level_Generator SHALL 使用逆向生成法创建关卡：从完成状态开始，随机执行合法的逆向Pour_Action进行打乱
2. WHEN 执行逆向Pour_Action THEN THE Level_Generator SHALL 验证目标瓶子有足够空间（≤4层），否则跳过该操作
3. THE Level_Generator SHALL 在打乱过程中记录所有操作，其逆序即为保底解法
4. THE Level_Generator SHALL 确保打乱后至少需要3步才能完成（避免过于简单）
5. THE Solver SHALL 使用IDA*算法（迭代加深A*）搜索最短解法，启发式函数h(s)=未完成瓶子数×2+顶部颜色不匹配数
6. THE Solver SHALL 设置单次搜索时间上限为2秒，超时则返回保底解法
7. THE Solver SHALL 使用Game_State的哈希值（所有瓶子内容的字符串拼接）避免重复搜索
8. FOR ALL 预设关卡 THE Level_Generator SHALL 在开发阶段预计算最优解法并硬编码到应用中

### Requirement 5: 解法提示功能

**User Story:** 作为玩家，我想要在卡关时查看解法提示，以便学习解题思路并继续游戏。

#### Acceptance Criteria

1. WHEN 玩家点击"提示"按钮且Interaction_Lock未激活 THEN THE Game_System SHALL 激活Interaction_Lock，显示"计算中..."加载动画，基于当前Game_State计算解法
2. WHEN 解法计算完成 THEN THE Game_System SHALL 高亮显示下一步操作的Source_Bottle（绿色边框2dp）和Target_Bottle（蓝色边框2dp）持续2秒，然后释放Interaction_Lock
3. WHEN 玩家点击"查看解法"按钮 THEN THE Game_System SHALL 显示模态解法面板，以列表形式展示从当前状态到完成的所有步骤，每行显示"步骤N: 瓶子X → 瓶子Y"
4. IF 解法计算超时（2秒） THEN THE Game_System SHALL 返回保底解法并显示"已找到解法（可能不是最优）"
5. THE Solver SHALL 在搜索解法时同时检测当前状态是否无解
6. IF 当前状态无解 THEN THE Game_System SHALL 显示"当前状态无解，建议撤销或重新开始"并提供"撤销"和"重置"快捷按钮
7. THE Game_System SHALL 提示次数按关卡独立计数，每关提供3次免费提示
8. THE UI_System SHALL 在提示按钮上显示剩余次数徽章（如"3"）
9. WHEN 玩家重玩关卡（重置或从关卡选择重新进入） THEN THE Game_System SHALL 重置该关卡提示次数为3
10. WHEN 使用提示后 THEN THE Game_System SHALL 在结算界面显示"使用了提示"标记，不影响星级评定
11. WHEN 解法面板显示时玩家点击关闭按钮或面板外区域 THEN THE Game_System SHALL 关闭面板，不执行任何操作

### Requirement 6: 撤销与重置功能

**User Story:** 作为玩家，我想要撤销错误操作或重新开始关卡，以便纠正失误。

#### Acceptance Criteria

1. WHEN 玩家点击撤销按钮且存在操作历史且Interaction_Lock未激活 THEN THE Game_System SHALL 恢复到上一步操作前的Game_State
2. THE Game_System SHALL 使用栈结构存储Game_State历史，最大容量100步（约50KB内存），超过时丢弃最早的状态
3. WHEN 没有可撤销的操作（栈为空） THEN THE Game_System SHALL 禁用撤销按钮（灰色显示，不可点击）
4. WHEN 玩家点击重置按钮 THEN THE Game_System SHALL 弹出确认对话框"确定要重新开始吗？"
5. WHEN 玩家确认重置 THEN THE Game_System SHALL 将关卡恢复到初始Game_State并清空操作历史栈
6. WHEN 执行撤销 THEN THE Game_System SHALL 播放200ms逆向动画（沙子从Target回到Source）

### Requirement 7: 用户界面

**User Story:** 作为玩家，我想要直观美观的游戏界面，以便获得良好的游戏体验。

#### Acceptance Criteria

1. THE UI_System SHALL 以网格布局显示Bottle，每行最多4个，Bottle宽度60dp，高度180dp，间距16dp
2. THE UI_System SHALL 为Sand_Layer使用8种色盲友好高对比度颜色：#E53935(红)、#FB8C00(橙)、#FDD835(黄)、#43A047(绿)、#00ACC1(青)、#1E88E5(蓝)、#8E24AA(紫)、#D81B60(粉)
3. WHEN Pour_Action执行 THEN THE UI_System SHALL 播放300ms动画：Source_Bottle倾斜15度，Sand_Layer以贝塞尔曲线移动到Target_Bottle
4. THE UI_System SHALL 仅支持竖屏模式（portrait），使用Modifier.fillMaxSize()配合padding适配不同屏幕
5. THE UI_System SHALL 在顶部显示：返回按钮（左）、"第N关"标题（中）、步数计数器"步数:X"（右）
6. THE UI_System SHALL 在底部显示操作栏：撤销按钮、重置按钮、提示按钮（每个48dp×48dp，间距24dp）
7. WHEN Bottle成为Completed_Bottle THEN THE UI_System SHALL 在Bottle顶部显示金色星星图标（24dp）
8. THE UI_System SHALL 在第1关开始时显示新手教程覆盖层：
   - 步骤1：箭头指向非空瓶子，显示"点击选中瓶子"
   - 步骤2：箭头指向目标瓶子，显示"点击另一个瓶子倒入"
   - 步骤3：完成操作后显示"太棒了！继续练习吧"
9. THE UI_System SHALL 在教程覆盖层提供"跳过教程"按钮
10. WHEN 玩家完成教程或跳过 THEN THE Game_System SHALL 保存教程完成状态，后续不再显示

### Requirement 8: 音效系统

**User Story:** 作为玩家，我想要有音效反馈，以便获得更好的游戏体验。

#### Acceptance Criteria

1. WHEN Pour_Action成功执行 THEN THE Audio_System SHALL 播放沙子流动音效（约300ms，与动画同步）
2. WHEN 关卡完成 THEN THE Audio_System SHALL 播放胜利音效（约1秒）
3. WHEN 操作被拒绝 THEN THE Audio_System SHALL 播放短促提示音（约100ms）
4. WHEN 点击按钮 THEN THE Audio_System SHALL 播放点击音效（约50ms）
5. THE UI_System SHALL 在关卡选择界面右上角提供音效开关图标，点击切换开/关状态
6. THE Audio_System SHALL 使用SoundPool预加载所有音效（应用启动时），避免播放延迟
7. THE Game_System SHALL 使用SharedPreferences保存音效开关状态，默认开启

### Requirement 9: 游戏进度保存

**User Story:** 作为玩家，我想要游戏自动保存进度，以便下次打开时继续游戏。

#### Acceptance Criteria

1. WHEN 玩家完成关卡 THEN THE Game_System SHALL 立即使用SharedPreferences保存：已解锁关卡ID集合、每关最佳步数Map、每关星级Map
2. WHEN 玩家退出游戏（Activity.onPause） THEN THE Game_System SHALL 保存当前关卡进度JSON
3. WHEN 游戏启动 THEN THE Game_System SHALL 检查是否有未完成进度，若有则在主界面显示"继续游戏"按钮
4. THE Game_System SHALL 使用Kotlin Serialization将Game_State序列化为JSON字符串存储
5. THE UI_System SHALL 在关卡选择界面每个关卡图标下方显示星级（1-3个星星）和最佳步数
6. THE Game_System SHALL 使用以下JSON结构存储游戏进度：
   ```json
   {
     "unlockedLevels": [1, 2, 3],
     "bestSteps": {"1": 5, "2": 8},
     "stars": {"1": 3, "2": 2},
     "soundEnabled": true,
     "tutorialCompleted": true,
     "currentProgress": {
       "levelId": 3,
       "moveCount": 5,
       "bottles": [["red","red","blue"], ["blue"], [], []],
       "hintUsed": false,
       "hintsRemaining": 2
     }
   }
   ```
7. WHEN 游戏启动时检测到数据损坏（JSON解析失败） THEN THE Game_System SHALL 重置为初始状态（仅第1关解锁）

### Requirement 10: Android平台兼容性

**User Story:** 作为玩家，我想要在Android 13设备上流畅运行游戏。

#### Acceptance Criteria

1. THE Application SHALL 设置minSdk为26（Android 8.0），targetSdk为33（Android 13）
2. THE Application SHALL 使用Kotlin 1.9+和Jetpack Compose 1.5+开发
3. THE Application SHALL 生成可安装的APK文件，大小不超过10MB
4. THE Application SHALL 冷启动（进程不存在）1.5秒内显示主界面
5. THE Application SHALL 在游戏过程中保持平均60fps帧率，动画期间最低不低于55fps
6. THE Application SHALL 锁定屏幕方向为portrait，不支持横屏和分屏模式
7. THE Application SHALL 不需要网络权限（纯离线游戏，移除广告功能）
