# 更新日志 (Changelog)

本文档记录了 Chest Cavity Beyond 所有版本的更改。

## 1.10.5 修复胸腔器官初始化回归与新增两栖生物分类

- 修复 1.10.4 引入的回归：胸腔数据已存在但尚未初始化时会被跳过初始化，导致此类生物的器官永久为空
- 修复范围覆盖海底神殿的远古守卫者，以及其他在生成阶段被提前创建胸腔数据的生物
- 新增 amphibious 实体标签与「两栖生物」胸腔类型，可通过数据包声明水陆皆可存活的生物，不再被误判为水生
- 青蛙与海龟的胸腔类型改为继承「两栖生物」模板

## 1.10.4 修复存量生物缺失胸腔器官

- 修复安装模组前已存在于存档中的生物没有胸腔器官的问题，此类生物现在会正常获得默认胸腔器官，与其他生物一致

## 1.10.3 修复反弹火球无法击杀恶魂

- 修复恶魂因抗火器官免疫火焰伤害，导致玩家反弹的火球无法将其击杀、「见鬼去吧」成就无法触发的问题
- 保留恶魂的火焰免疫属性，仅当玩家反弹（或发射）的大型火球命中恶魂时，仍按原版造成必杀伤害

## 1.10.2 修复便携唱片机声音偏移

- 修复胸腔装有便携唱片机时音乐位置偏移的问题，携带者移动时音乐始终稳定在耳边播放

## 1.10.1 修复胸腔类型名称翻译

- 修复劫掠兽与炽足兽的胸腔类型名称显示异常（此前显示为原始代码键名），现正确显示为「劫掠兽」与「炽足兽」

## 1.10.0 配置随存档同步与便携唱片机

> ⚠️ **注意**：配置系统大改！所有数值配置不再读取 config 文件夹中的旧全局配置文件，改为随每个存档独立保存，由服务器统一管理并自动同步。升级后旧配置不会自动迁移，请重新设置；联机时以服务器配置为准，客户端本机修改不再生效。

- 火焰/冰霜免疫阈值、开胸条件、守卫者激光距离、末影传送尝试次数、生物器官技能等全部数值配置改为随存档保存，由服务器统一管理
- 进入服务器时配置自动同步，客户端属性显示与技能判定始终跟随服务器，不再受本机配置文件影响
- 联机时所有玩家看到的效果一致，老玩家需要在新存档中重新设置对应配置
- 修复光合作用对非玩家生物不生效的问题，苦力怕等生物现在也能触发回血
- 新增便携唱片机，可放入一张音乐唱片和一块羊毛，播放时可获得对应的药水效果
- 同一张音乐唱片在不同世界中可能对应不同的药水效果
- 播放时音乐跟随装备者移动，附近玩家也能听到，并显示音符粒子
- 放入羊毛后播放静音且不显示粒子，但药水效果仍会生效，取出羊毛可恢复声音
- 播放期间悦灵与鹦鹉会跟着跳舞
- 装备便携唱片机后，音乐唱片提示会显示对应的药水效果
- 便携唱片机可由唱片机合成，也可还原为唱片机
- 生物可自动使用便携唱片机播放音乐
- 新增效果筛选配置，可使用黑名单或白名单限制唱片可获得的药水效果
- 修改配置后无需重启服务器，血液过滤与实体尺寸立即按新配置生效
- 修复修改「胸腔尺寸副作用」开关后，已加载生物与重新进入世界的生物体型不更新的问题
- 熔岩行者改为炽足兽肾脏的被动效果
- 修复火焰/冰霜抗性属性描述
- 火焰/冰霜免疫阈值默认值调整为5/10/15与5
- 修复火焰/冰霜抗性达到免疫阈值后仍显示减伤比例的问题

## 1.9.2 光合作用属性调整与传送技能修复

- 光合作用每次触发时额外恢复1点生命值
- 修复末影阑尾传送技能未排除潜影贝，导致潜影贝每5秒触发传送严重影响游戏体验

## 1.9.1 异步区块加载兼容修复

- 实体初始化逻辑投递至主线程执行，兼容C2ME等异步区块加载模组
- 胸腔类型回退注册添加synchronized保护，防止并发写入损坏
- 血液过滤周期偏移改用ThreadLocalRandom，避免工作线程访问非线程安全的随机源

## 1.9.0 新增玄武岩器官系列与属性显示完善

- 新增玄武岩器官系列，提供火焰抗性与熔岩游泳速度加成，附带水虚弱效果
- 新增玄武岩胸腔类型，猪灵蛮兵改为玄武岩类型
- 新增炽足兽肾脏，提供火焰抗性与熔岩行者加成，附带水过敏效果
- 新增炽足兽胸腔类型
- 抗火生物器官系列新增熔岩游泳速度加成
- 新增共生肠道，食用花朵获得对应迷之炖菜药水效果
- 新增巫蛊之肝，清除自身所有药水效果
- 炼金腺新增解毒属性
- 新增女巫与哞菇胸腔类型，女巫与哞菇改为对应类型
- 新增村民变女巫、哞菇变牛、猪灵僵尸化等转换的器官转换映射
- 新增熔岩游泳速度属性，提升在熔岩中的移动速度
- 新增熔岩行者属性，允许在熔岩表面行走，潜行时失效
- 新增水虚弱属性，在水中降低挖掘速度与攻击伤害
- 火焰抗性达到阈值时清除熔岩迷雾并隐藏火焰屏幕覆盖层
- 熔岩中跳跃与下沉受熔岩游泳速度加成
- 熔岩中疾跑水平衰减对齐水中机制，免疫时按熔岩游泳速度减缓额外下沉重力
- 力量与速度属性缩放系数统一并下调，平缓属性堆叠收益曲线
- 盐水型肌肉游泳速度加成上调
- 补全游泳速度、幸运、击退抗性、重力、交互距离等原版属性的属性显示
- 接入NeoForge ConfigurationScreen，模组列表可直接打开配置界面
- 配置项按功能分组（Organ、ChestOpener、SkillParameters、Immunity、MobSkill）
- 新增配置项与分组的中英文本地化
- 配置注释精简为纯英文，移除冗余双语注释

## 1.8.12 新增劫掠兽胸腔类型与JEI缓存修复

- 新增劫掠兽专属胸腔类型
- 补全节肢生物、海龟、青蛙、兔子、史莱姆、岩浆怪的胸腔类型回退检测
- 修复跨维度重生时 JEI 客户端缓存未清理的问题
- 手术附魔改为附魔台可获取

## 1.8.11 跨界呼吸效率修复

- 修复两栖型生物呼吸回复速率异常的问题

## 1.8.10 新增生物胸腔类型与效果同步修复

- 新增力量型动物（北极熊、嗅探兽）、疣猪兽、速度型动物（猫、豹猫）、弹跳型动物（山羊）的胸腔类型
- 修复有害效果时长调整在客户端重复执行，导致效果时长显示错误的问题

## 1.8.9 器官属性平衡调整与效果同步修复

- 调整抗火、末影、盐水等器官系列属性数值
- 部分器官新增属性（蛛丝腺交互范围、毒腺解毒、活性烈焰棒力量等）
- 修复效果同步在效果尚未添加到实体时误触发的问题
- 解毒免疫持续时间阈值默认值上调至 20 tick

## 1.8.8 属性缩放公式调整与解毒免疫阈值

- 新增平方根反比缩放算法，正数区间衰减曲线更平缓，缓解高属性堆叠下的收益递减惩罚
- 解毒效率、凋零化、耐力、肺活量的缩放统一由指数反比改为平方根反比
- 新增配置项「解毒免疫持续时间阈值」，缩减后有害效果持续时长不超过此值时直接免疫
- 解毒/凋零化效果处理跳过瞬时效果
- 凋零化属性显示新增「持续时间%」字段
- 解毒效率描述补充免疫阈值说明
- 雪之核心新增 5 点冰霜抗性
- JEI 胸腔类型页面实体由刷怪蛋图标改为 3D 实体模型渲染，按碰撞箱自适应缩放并跟随鼠标转头
- JEI 胸腔页面悬停器官槽位时显示完整器官 tooltip，复用页面虚拟实体生成胸腔数据
- 开胸器现在可以在铁砧上合并附魔
- 胸腔类型注册表改用 LinkedHashMap，保持注册顺序稳定
- 食草动物瘤胃技能描述细化，区分玩家（饥饿值/饱和度）与生物（回血）的恢复效果数值
- 盔甲架胸腔类型标记为不需要呼吸和健康

## 1.8.7 熔炉内核降级转换逻辑修复

- 修复熔炉内核技能降级时「转换后时长已达上限则免费降级」的问题，降级必须消耗1个燃料才生效
- 降级时首次消耗燃料允许总时长超过上限，但不超过上限的1.5倍

## 1.8.6 动态属性刷新完善，熔炉内核与食草动物瘤胃调整

- 运行时器官变更启用多轮迭代刷新动态器官属性，modifier 收敛检测改用浮点容差比较
- 调整熔炉内核技能效果持续时间换算，按等级折算保持总收益守恒
- 铁器官烧炼产物由8铁粒改为1铁锭
- 食草动物瘤胃Goal技能回血量接入消化与营养属性体系，消化能力不足时不触发
- `refreshOnOrganChange` 重命名为 `refreshDynamicAttribute`，属性刷新职责移至框架层

## 1.8.5 远古器官属性平衡调整

- 调整远古器官属性数值（多数由 2 上调为 3，部分特殊调整）
- 守卫者之眼与远古守卫者之眼交互范围属性上调

## 1.8.4

- 移除 `IOrgan` 接口，统一使用 `Organ` 类
- `ChestCavitySlotContext` 和 `OrganChangeEvent` 移除冗余 `entity` 参数，改为从 data 获取
- 新增器官动态刷新机制：标记的器官在其他器官变化时自动重算属性，初始化多轮迭代至属性稳定
- 新增器官受伤结算后回调 `afterHurt`
- 新增器官技能使用事件与技能冷却中事件
- 胸腔数据同步迁移至 Attachment 框架，器官变更/技能槽位/呼吸健康标志均改为增量同步
- 技能槽位选择随胸腔数据持久化，重进游戏后恢复
- 统一宠物 AoE 友善过滤，修复同主宠物连锁反击
- 新增配置项控制宠物是否反击玩家/其他宠物
- 蜘蛛丝腺/羊驼肺自动技能排除对应原生实体
- 新增标签下不同种类器官数量统计
- 修正结晶化属性描述文案

## 1.8.3 复活兜底与显示修正

- 新增复活安全兜底：玩家复活后若缺失关键器官（心脏/肺/脊柱/肾脏），自动优先填充空槽，空槽不足时按优先级替换非关键器官，避免反复死亡循环
- 熔炉内核主动技能新增动态公式展示（按 Ctrl 展开「200÷等级÷20」），同时熔炉之力属性 tooltip 改为显示恢复间隔、效果等级、最大持续时间
- 显示等级统一改用 amplifier+1，与游戏内效果等级（如「中毒 I」对应「Lv1」）保持一致
- 修复 `/chestcavity` 命令传入无效 size 时被静默回退到默认值的问题，改为抛出「无效的胸腔容量大小」错误
- 术后缝合附魔触发回血后，对开胸器物品施加 1 秒冷却，防止连续触发刷血

## 1.8.2 新增手术附魔与安全手术修复

- 新增麻醉手术附魔：成功开胸时对目标施加 3 秒缓慢效果，等级等于附魔等级
- 新增术后缝合附魔：关闭胸腔界面时，每级为目标恢复 1 点生命值
- 修复安全手术附魔在生效的情况下，仍会对宠物开胸的 bug
- 调整安全手术拦截优先级，使其在生命值检查和液压钳逻辑之前生效
- 修复开胸伤害被攻击者增伤器官异常放大导致杀死目标生物的问题，开胸伤害现在跳过攻击者器官的 attack 回调
- 修复 `ChestCavityData` 初始化标记被反序列化无条件置为 true 的问题，改为持久化保存并在老存档（≤1.8.1）兜底为 true

## 1.8.1 Tooltip 动态公式展示与管线签名重构

- 新增 DynamicValues / FormulaValue，支持按 Ctrl 展开效果计算公式
- Tooltip 管线统一使用 ChestCavitySlotContext 替代 (data, index, stack) 三元组
- TooltipsKeyContext 由 Shift/Sprint 改为 Shift/Ctrl，改用 Screen.hasShiftDown/hasControlDown
- OrganTooltip.Builder 新增 dynamicPassiveEffect / dynamicActiveSkill / hint，按需自动挂载 Ctrl 提示
- TooltipUtil 新增 dynamicEffectLines 及 formulaOperator/attributeName/tagName/tagOrganCountName 辅助方法
- ChestCavityUtil 新增 getAdjacentSlots / getOrganCountWithSelf / getMirrorSlotIndex（WAIC 迁移预备）
- 语言文件：使用 %s 占位符合并 hint 三段拆分，新增 formula.tag_organ_count

## 1.8.0

- 新增宝藏附魔原始回归：器官属性 × 1.5，通过考古可疑方块 25% 概率获取附魔书
- 新增 AppleSkin 兼容：食物显示值与回血估算按本模组消化/新陈代谢/耐力实际计算
- 重构新陈代谢机制，值过高导致的击穿原本18饥饿值的保护下限的bug已修正
- 修复盾牌格挡时仍触发末影弹射物闪避的问题
- 打开自身胸腔界面时 tooltip 数据来源修正

## 1.7.1

- 修复生物因自伤将自身设为目标，导致不断攻击自己的问题
- 改进器官投射物发射点，现在会根据生物体型自动缩放，小型生物和大型生物的弹道起点更加合理
- 修复部分两栖类生物被误判为水生生物，导致在陆地上窒息的问题
- 新增对 Ribbits 模组生物的胸腔类型支持

## 1.7.0

- 装备器官的生物现在能自动施放器官技能
- 部分器官新增被动交互效果
- 新增生物器官技能相关配置项

## 1.6.2

- 新增 TargetResolver，将射线命中的子部件解析为父 LivingEntity
- 同时拦截 interact 和 interactAt 两条交互路径，确保 Item.use() 正常触发
- 开放 ChestCavityRegisterEvent#registerTargetResolver 供第三方模组注册
- JEI 催化剂改为遍历 chest_openers tag，支持所有开胸器变体
- JEI 胸腔槽位从 InputSlot 改为 OutputSlot

## 1.6.1

- 修复 JEI 胸腔类型页面滚动翻页检测逻辑，不再在非边界处误翻页

## 1.6.0

- 新增 JEI 兼容，提供胸腔类型信息页面插件
- 守卫者之眼、远古守卫者之眼新增方块交互范围属性，并且远古守卫者之眼的属性提升为原来的2倍
- `AttributeDisplay` 新增 `valueEffect` 实时效果描述
- `addConversion` 器官转换规则按目标胸腔类型隔离

## 1.5.0

- 新增器官**炼金腺**（Alchemist Gland）：可存储药水效果，激活时将存储的药水效果施加给自身
- 修复属性同步问题：此前属性同步仅在器官替换时触发，现在任何关联属性变更都会自动同步

## 1.4.11

- 新增冰霜抗性阶梯免疫机制：根据冰霜抗性数值免疫冻结伤害并清除冰冻进度，阈值可配置（`frostImmunity`）
- `minChestOpenMaxHealth` 配置最大值上限从 40 提升至 Integer.MAX_VALUE
- 新增 `chestOpenBaseHealthRatio` 配置：超出直接开胸阈值时，目标当前生命值需低于最大生命值的该比例才能开胸（默认 0.3）

## 1.4.10

- 新增液压钳附魔：开胸时消耗目标胸甲耐久（每级 25 点），若胸甲被破坏则可正常开胸
- 新增火焰抗性阶梯免疫机制：根据火焰抗性数值分级免疫热方块/火焰/岩浆伤害，阈值可配置

## 1.4.9

- 修复跳跃属性安全摔落距离比例失衡问题：改为基于实际跳跃高度按原版比例同步缩放(2.4倍)
- 削弱史莱姆核心：移除普通消化和营养属性
- 削弱粘液胃：移除普通消化和营养属性，腐食营养 4→2
- 削弱熔岩胃：火焰抗性 4→3，消化 3→2，营养 3→2

## 1.4.8

- 修复默认器官配平机制对 `ADD_MULTIPLIED_TOTAL`（最终乘算）不生效的 Bug：补偿修饰符改为按操作类型分别生成（`default_value`、`default_base`、`default_total`），确保乘算类器官的配平正确抵消
- 新增非玩家实体器官冷却机制（`OrganCooldownTask`）：非玩家实体现在也能正确使用器官技能冷却

## 1.4.7

- 新增通用配置 `chestplateBlocksChestOpener`：控制胸甲是否阻挡开胸器打开胸腔（默认开启）

## 1.4.6

- 修复其他模组添加的实体子类（如矿石苦力怕）因无法匹配胸腔类型而丢失功能的问题：`ChestCavityTypeManager.getType()` 的回退逻辑新增 17 种 `instanceof` 检测，覆盖多种实体
- 创造模式玩家使用开胸器时跳过 `canOpen` 和胸甲阻挡检查，不再受到限制
- `AttributeDisplay` 属性显示信息重构：`showWhenZero` 替换为 `hideValue`（通用隐藏值）+ `percentageDisplay`（百分比格式显示），Builder 支持自动推断 `PercentageAttribute` 和默认隐藏值
- 开胸器交互取消判断从 `ItemStack.is(Item)` 改为 `ItemStack.is(TagKey)`，使其他模组通过 `chest_openers` 标签添加的开胸器物品也能正确触发交互取消

## 1.4.5

- 胸腔类型注册名从 `String` 改为 `ResourceLocation`，避免不同模组之间的命名冲突，与 Minecraft 注册体系保持一致
- 胸腔类型新增 `setFourthRow`、`setFifthRow`、`setSixthRow` 便捷方法，补全 4~6 行器官设置的支持
- 轮盘菜单（技能选择界面）打开时自动聚焦到当前已激活的技能，方便快速切换

## 1.4.4

- 新增 `chest_openers` 物品标签，并将相关附魔的支持物品改为标签引用
- 重构器官 Builder：新增 `wrap()` 包装构建器，支持在保留原器官配置的基础上局部覆盖属性、技能和其他回调
- 提高了吃草的恢复量：矮草丛/草方块每次由 1 点饥饿值和 0.4 点饱和度提升至 2 点饥饿值和 4 点饱和度，高草丛会触发两次恢复

## 1.4.3

- 修复了 DragonSurvival（龙之生存）兼容性，⚠️ **海洋龙/洞穴龙仍需要装备鳃（水下呼吸属性 `WATER_BREATH`）才能在水中/熔岩中呼吸**

## 1.4.2

- 新增物品**生物分析仪**（Biological Analyzer）：可以右键查看自身/目标的胸腔属性，也可通过 `/chestcavity <targets> attributes` 命令查看，属性名可悬停查看详细描述
- 新增 `AttributeDisplay` 属性显示信息类：通过 Builder 模式构造，支持 `showWhenZero`（值为0时是否显示）、`priority`（显示优先级）字段
- 新增 `AttributeDisplayManager` 属性显示管理器：33 个属性按功能分组分配优先级（生存核心 40 → 体能基础 30 → 代谢系统 20 → 专食消化 10 → 特殊能力 0）
- 调整器官 Tooltip 渲染管线顺序为 Tags → Description → Attributes → ShiftHint，Description 现在显示在 Attributes 之前
- 修正熔炉内核技能描述：「效果等级等于熔炉之力属性值减1」→「效果等级等于熔炉之力属性值」
- 补充毒腺被动效果描述：新增「可与任意药水合成以更换存储的药水效果」说明

## 1.4.1

- 修复末影器官的传送技能与航空学（Create: Aeronautics）结构的交互。

## 1.4.0

> ⚠️ 此版本改动较大，部分 API 不向后兼容，请备份存档后更新。

- 新增器官工具提示管线系统（`OrganTooltip`）：将原本分散的 `descriptionTooltip`、`attributeTooltip`、`skillTooltip` 三个回调统一合并为 `organTooltip` 单一回调，通过 Builder 配置 Tags → Attributes → Description → ShiftHint → PassiveEffect → ActiveSkill 六段渲染管线，每段均提供 afterXxx 注入点
- 新增客户端配置 `detailedTooltips`：控制器官 tooltip 默认显示模式（详细/简略），可通过配置文件或按住 Shift 切换
- 新增被动效果/主动技能分层显示：器官 tooltip 中的技能描述区分为「被动效果」和「主动技能」两段，各自支持简略（`.simple.0~N`）和详细（`.0~N`）双语系索引格式
- 新增标签显示注册系统：`ItemTagManager` 新增 `TagDisplay` 注册/查询引擎，支持颜色、优先级自定义，附属模组可通过 `register` 系列方法注册自定义标签显示
- 新增 `TooltipSectionFunction` 函数式接口，作为工具提示段落渲染标准接口
- 简化 `ChestCavityUtil.createContext`：移除冗余的 `entity` 参数，改为从 `data` 中自动获取
- 修复 `ChestCavityMenu` 关闭音效仅在客户端播放的问题：改为通过 `level.playSound` 双端同步
- 修复铁傀儡修复技能（`OrganSkillUtil`）搜索铁锭时未在首次匹配后 break 的问题
- 修复 `ChestCavityTypeManager` 亡灵类型推断错误：Zombie 实体被错误注册为 `SKELETON` 类型，改为 `UNDEAD`
- `ChestCavityData` 新增 `setNeedBreath`、`setNeedHealth` setter 方法
- 尝试兼容 Controllable 手柄模组：虚拟光标点击、右摇杆滚轮、按键映射均可操作环形菜单，但不保证完全兼容
- 环形菜单（OrganSkillScreen）新增键盘/手柄导航：注册 `SKILL_PREV`（上一个技能）、`SKILL_NEXT`（下一个技能）、`SKILL_CONFIRM`（确认选择）三个按键绑定，支持方向键切换、滚轮切换、空格确认，鼠标左键/确认键均可确认选择

## 1.3.5

- 新增「是否需要健康」系统：`ChestCavityType` 新增 `needHealth` 属性，设为 `false` 的实体不会因健康值 ≤ 0 而持续受伤；亡灵、骷髅、凋灵骷髅、凋灵默认不需要健康

## 1.3.4

- 新增实体转换时的器官自动转换系统：村民→僵尸村民时器官自动变为腐化版（MUSCLE→ROTTEN_MUSCLE 等），僵尸村民治愈同理；支持 HUMAN↔UNDEAD、ANIMAL→UNDEAD 三组完整映射
- 新增 `OrganConversionEvent.Pre` / `Post` 事件，允许外部模组干预或接管器官转换逻辑（Pre 可取消默认转换）
- 新增 `ChestCavityType#addConversion` 系列 API（4 个重载），支持简单物品映射、条件匹配、完整回调等多种转换注册方式
- 调整 `attack` 回调时机：从 cancel 检查后移至检查前，确保攻击行为（无论是否被取消）必定触发攻击者器官的 attack 效果

## 1.3.3

- 新增 `OrganSkillConsumer` 函数式接口作为器官技能回调，返回值控制是否添加冷却：`true` 表示技能成功执行并添加冷却，`false` 表示技能未执行不添加冷却
- 新增 `ChestCavityRegisterCompletedEvent` ，在所有胸腔类型注册完成后触发，支持第三方模组替换或移除已注册的胸腔类型映射
- 新增 `OrganRegisterEvent` 和 `OrganRegisterCompletedEvent`，供外部模组添加、替换或移除器官能力
- 重命名 `RegisterChestCavityEvent` → `ChestCavityRegisterEvent`，命名风格统一

## 1.3.2

- 新增 `/chestcavity <targets> resetorgans` 命令，可将目标实体的胸腔器官重置为默认

## 1.3.1

- 修复 `ChestCavityData` 反序列化的向后兼容性：同时兼容旧版 NBT 键名（`Size`、`Items`、`Slot`）和新版键名（`chestCavitySize`、`items`、`slot`），避免旧存档升级后胸腔数据丢失

## 1.3.0

- 新增胸腔容量系统，支持 4 种大小（3~6 行，27~54 槽位），胸腔界面根据容量自动调整布局和背景纹理
- 新增 `/chestcavity` 命令（OP 权限），可调整目标实体的胸腔容量大小
- 器官技能快捷键从 27 个扩展至 54 个
- 胸腔容量缩小时多余器官先尝试放入玩家背包，放不下则掉落到脚下
- 血毒过滤效果增加中毒等级放大（每 2 点过滤不足 +1 级中毒）
- 修复史莱姆、岩浆怪、雪傀儡、旋风人缺少对应基础属性补偿的问题
- 气体囊新增呼吸恢复 +0.25
- 修复属性修饰符 tooltip 浮点数显示不精确的问题（如 `1.5001` → `1.5`）

## 1.2.1

- 新增冰霜抗性属性，使用原版 `is_freezing` 伤害类型标签，与火焰抗性机制对等

## 1.2.0

- 修复了服务端启动时因客户端包处理器引用客户端类导致的崩溃
- 调整龙器官属性数值（属性全面提升至 5，击退抗性降低至 1，结晶化不变）
- 幽匿心脏：健康 2 → 3，幽匿核心：健康 4 → 5，击退抗性降低至 1

## 1.1.9 fix

- 修复了熔炉之力的除零错误

## 1.1.9

- 彩蛋更新

## 1.1.8

- `ChestCavityData` Task API 重命名：`hasTask` → `hasTaskIf`、`getFirstTask` → `getFirstTaskIf`、`removeTask(Predicate)` → `removeTaskIf`，消除与 `removeTask(IChestCavityTask)` 的 lambda 歧义
- `organ_loss` 和 `open_chest` 伤害类型新增玩家击杀消息
- 调整 `golem_core` 和 `golem_cable` 器官属性数值

## 1.1.7

- `cooldown` 支持动态冷却，可根据上下文动态决定冷却时间
- 器官 tooltip 系统新增槽位索引（index）参数，表示器官在胸腔中的槽位索引（-1 表示不在胸腔中）

## 1.1.6

- 新增 `heal` 器官回调：在 `LivingHealEvent` 中触发

## 1.1.5

- 重构 Mixin 业务逻辑，将逻辑从 Mixin 类中提取到独立工具类：新增 `MixinUtil`和 `MixinClientUtil`
- `Organ.Builder` 支持通过 `Function<Item.Properties, Item>` 构造自定义 Item 子类
- `otherOrganChange` 回调时机优化：统一在 `setStackInSlot` 中触发（属性更新之后），不再在 `organAdded`/`organRemoved` 中分别触发

## 1.1.4

- 改进 `otherOrganChange` 器官回调：参数从 `(ItemStack, boolean isAdded)` 改为 `(ItemStack oldStack, ItemStack newStack)`，支持检测器官替换操作
- `ChestCavityData` 新增 `getFirstOrgan()` 方法
- `ChestCavityData` 新增 Task 管理方法：`hasTask()`、`getFirstTask()`、`removeTask()`、`removeTasks()`、`clearTasks()`

## 1.1.3

- 新增 `otherOrganChange` 器官回调：当胸腔内其他器官被添加或移除时触发
- 新增 `organSkillOnCooldown` 器官回调：当器官技能处于冷却状态时触发
- 新增 `OtherOrganChangeConsumer` 函数式接口到 `api.function` 包
- Builder 新增 `otherChange(OtherOrganChangeConsumer)` 和 `skillOnCooldown()` 构建方法
- `IOrgan` 接口新增 `otherOrganChange(ChestCavitySlotContext, ItemStack, int, boolean)` 方法
- `IOrgan` 接口新增 `organSkillOnCooldown(ChestCavitySlotContext)` 方法

## 1.1.2

- 重构器官构建系统：`OrganBuilder` 合并为 `Organ.Builder`
- 修复腐食消化和熔炉力量效果机制
- 优化攻击事件处理逻辑

## 1.1.1_fix

- 修复了默认不可开胸的bug（原 `unopenable` 默认返回 `true` 导致所有实体默认不可开胸）
- API优化：`ChestCavityType` 的开胸判断方法从 `unopenable/isUnopenable/setUnopenable` 重命名为 `canOpen/canOpen/setCanOpen`，逻辑取反，命名更直观

## 1.1.1

- 改进了胸腔类型的不可开胸判断机制，现在支持根据玩家和实体动态判断是否可开胸
- 修复了无限持续时间药效可以被修改的问题
- 新增类型安全的器官属性修饰符 API（`addValueAttribute`、`baseMultipliedAttribute`、`totalMultipliedAttribute`）
- 重构了器官定义系统，简化了 `OrganBuilder` 使用方式
- 新增 `AttributeEntry` 和 `OrganModifierConsumer` 接口
- `ChestCavityData` 新增 `getOrganCount` 方法，支持多种方式统计器官数量
- `ChestCavityUtil` 新增 `isOrgan` 方法，用于检测物品是否为器官

## 1.1.0

- 完善了可序列化任务系统，新增 `ChestCavityData` 参数，反序列化时可以访问胸腔数据上下文

## 1.0.9

- 创造模式标签页新增附魔书
- 新增可序列化任务系统（`ISerializableTask`、`TaskManager`）

## 1.0.8

- 新增了 `OrganChangeEvent` 事件，当胸腔中的器官被添加、移除或替换时触发
- 新增了 `chestCavityOpen` 和 `chestCavityClose` 器官回调方法，在胸腔界面打开/关闭时触发
- 重构了 `incomingDamage` 器官方法，现在使用 `LivingIncomingDamageEvent` 事件代替 `DamageSource` 和 `DamageContainer`

## 1.0.7

- 新增了 `incomingDamage` 器官方法，在 `LivingIncomingDamageEvent` 事件中触发
- 优化了器官技能冷却系统，通过 `cooldown()` 方法统一设置冷却时间

## 1.0.6

- 新增了 OwnableEntity 所有者开胸功能，玩家可以直接打开自己驯服的实体的胸腔（如狼、猫等）
- 修改了 SAFE_SURGERY 附魔，使其也影响已驯服的实体开胸

## 1.0.5

- 新增了胸腔类型默认属性加成功能
- 新增了胸腔类型不可开胸控制，可为特定生物（如多阶段 Boss）设置不可开胸，并支持自定义消息提示

## 1.0.4

- 修复了苦力怕不能移动的错误

## 1.0.3

- 修复了骨头能够合成腐肉的合成表错误
- 修复了生物胸腔内有门时，开胸依旧会造成伤害的错误
- 新增了生物胸腔内有门时，关闭胸腔菜单会播放箱子关闭音效的功能

## 1.0.2

- 新增了基本的胸腔类型推断功能，能够识别一些未注册胸腔类型的实体

## 1.0.1

- 将最低可开胸的生命值要求从 20% 提升至 30%
- 从村民可交易列表中移除开胸器附魔
