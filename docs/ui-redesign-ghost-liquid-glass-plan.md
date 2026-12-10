# medTimer 主界面视觉改造调研与实施计划

> 状态：第三版已实施（Backdrop 真玻璃底栏 + 概览内容穿栏），模拟器验收通过，待真机复核  
> 编制日期：2026-12-09（Asia/Shanghai）  
> 项目：medTimer Android medication reminder  
> 参考方向：Ghost Downloader 3 Android 客户端的信息呈现与交互组织；iOS 27 液态玻璃观感（作为视觉灵感，不是对 Apple 系统组件的逐像素复制）

## 1. 执行摘要

建议以 medTimer 现有的 Jetpack Compose + Material 3 Expressive 为技术基础，先重构“今日概览”主界面视觉，不迁移业务逻辑、不替换导航和 ViewModel。以 Ghost Downloader Android 版近年原生 Compose / Material 3 重写为技术与交互参考，重点借鉴其任务卡片信息层级、状态清晰、动作固定、详情渐进披露和设置动效；再把这些原则转换为服药提醒的“今日状态—周日期—提醒事件—快捷操作”界面。

所谓“液态玻璃”建议理解为半透明材质、背景透色、柔和高光/边缘、悬浮层次和流畅动效的综合表达。Android 上应优先采用轻量、可访问、可降级的 Compose 绘制方式；避免大面积实时模糊、低对比度文字、过度透明、全屏悬浮遮挡或强依赖特定系统版本。应保留系统动态颜色、暗色模式、字体缩放、TalkBack、横屏/大屏适配和 FOSS/full 两种构建变体。

**推荐决策：**先交付单一主界面的视觉原型/实现，再根据截图与用户反馈决定是否扩展到药品列表、统计、设置等页面。无需在第一阶段加新依赖或整体迁移导航。

## 2. 调研范围与证据

### 2.1 Ghost Downloader 3

- 项目发布说明 v4.4.0 明确记录 Android 客户端已原生重写为 Jetpack Compose 与 Material Design 3；因此它可作为 Android 原生 Compose 应用的工程参考。
- 同一版发布说明指出任务详情面板、点击任务名称打开文件/点击信息行查看详情、任务卡片固定一组按钮且不可用操作置灰、设置页展开折叠更平滑等变化。这些是可迁移的交互原则，不应直接照搬下载器视觉或业务结构。
- 项目说明 Android 支持后台下载、完成通知等移动使用场景。结合公开材料可确认其重视 Android 原生体验；但公开 README/release 页面并未充分呈现当前 Android 主页的完整静态截图，详细屏幕布局和玻璃效果无法仅凭这些页面可靠断言。
- 当前文档据可访问的 GitHub README、v4.4.0 发布说明和版本发布信息进行桌面调研；真正开始开发前，建议再用目标 APK/项目截图对照实际主界面与交互。

### 2.2 medTimer 当前工程

- 主界面是 `:feature:ui` 中的 Compose 概览界面，通过 Fragment + ComposeView 与既有 Navigation Component 集成。
- 概览包含顶部栏、周日期选择、筛选、提醒事件列表、提醒状态操作、手动记录剂量入口、警告提示等；界面已有对应 ViewModel/state-holder、测试标签及多项界面测试。
- `AppNavigation` 使用 Material 3 Adaptive Navigation Suite，小屏为底部导航、大屏为 Navigation Rail；顶层目标包括概览、药品、统计。
- 全局共享主题为 `MedTimerTheme`，基于 `MaterialExpressiveTheme`，当前支持动态颜色、暗色和替代暗色方案。现有技术栈包含 Compose BOM、Material 3 Adaptive、Compose UI test 等，原则上能以现有依赖先开展主界面视觉调整。
- Compose 约定要求共享主题/组件放在 `:core:ui`，功能专属 UI 放在对应 feature 模块；新页面采用 stateful/stateless composable 对，保留 ViewModel/state-holder 架构。

## 3. 设计目标与边界

### 目标

1. 让用户打开应用后快速回答：今天有哪些提醒、哪些已完成、下一次提醒是什么。
2. 用清晰的卡片层级与状态强调降低阅读成本，统一主色、语义色、圆角、间距、动效节奏。
3. 通过受控的半透明表面和轻量高光塑造“液态玻璃”质感，同时保证文字与提醒状态可读。
4. 视觉更新不改变药物计划、提醒调度、通知、剂量记录、筛选、批量操作等既有行为。
5. 在常见手机尺寸、暗色模式、较大字体、系统动态颜色和平板/横屏环境保持可靠。

### 非目标（首期）

- 不照搬 Ghost Downloader 的页面、图标、文案或专有视觉资产；只提炼通用交互原则。
- 不把 medTimer 改造成下载管理器式导航或新增不相关的信息架构。
- 不一次性改造所有 Fragment/XML 页面，不迁移 Navigation Component，不重写 ViewModel/domain。
- 不默认引入第三方模糊/玻璃依赖；不要求用户升级系统或授予额外权限。
- 不把“iOS 27”描述成 Android 原生能力或苹果官方规范；该说法在本方案中仅是用户提出的审美方向。

## 4. 视觉与交互建议

### 4.1 主界面信息结构

建议概览页面按纵向优先级组织：

1. **顶部问候/日期区域**：页面标题与当前日期清楚、稳定；右侧保留当前功能入口。滚动时可考虑紧凑化，但不牺牲日期语境。
2. **今日摘要玻璃卡片**：展示待服/已完成/下一提醒等少量关键摘要，指标取决于现有状态可安全提供的数据；避免新增复杂统计逻辑。
3. **周日期选择器**：作为独立、触控面积充足的选择条，当前日期有高对比实底或边框标识，不只依靠颜色。
4. **筛选控件**：以紧凑的胶囊/分段控件呈现，当前筛选态清楚，并保留无障碍语义。
5. **提醒事件卡片**：每张卡有药品名、时间、剂量/说明、明确状态和可用操作；主动作清晰，次要操作放入展开/溢出位置。不可用动作应视觉置灰且不可触发。
6. **悬浮快捷操作**：手动记录入口可采用圆形/胶囊 FAB；注意不覆盖事件末尾、系统手势区域或导航栏。

### 4.2 底部浮动液态玻璃导航

- **纳入首期范围**：底部导航栏是主界面的核心视觉组成，不作为后续可选事项。小屏设备上将现有底部 `NavigationSuiteScaffold` 导航呈现为位于内容上方的悬浮圆角胶囊/岛状容器，与概览卡片使用同一套玻璃材质、描边和阴影令牌。
- **结构与定位**：导航容器保持在屏幕下方安全区之上，四周留出可见的背景间距；采用独立 overlay/内容插槽实现时，要为内容预留对应底部空间，确保最后一条提醒可滚动到导航栏上方，不被遮挡。系统手势区和导航栏 inset 必须纳入布局计算。
- **选中态与未选中态**：选中目标用高对比的柔和实底/内嵌胶囊、图标与标签明确标识；未选中项降低视觉权重但保持可辨。不能仅靠模糊或颜色区分，也不得隐藏必要的可访问名称。
- **交互与动效**：保留概览、药品、统计三个现有导航目标、测试标签、点击行为和目的地同步；选中切换可做轻量形变/淡入动效，避免导航条整体大幅位移或弹跳。
- **自适应策略**：浮动胶囊优先用于手机底部导航布局；宽度达到现有断点后继续使用 Navigation Rail，除非后续明确要求大屏也更换。横屏紧凑高度下需验证容器不会遮挡内容。
- **材质降级**：导航栏作为高频触控区域，文本和图标表面应比背景更稳定、对比更高。透明度/模糊不支持或性能不足时降级为不透明的高层级 surface 容器，仍保留浮动形态、圆角、描边和阴影。

### 4.3 液态玻璃设计令牌（提案，待原型确认）

- **底层背景**：低对比、微弱色彩光晕或柔和色块；避免持续动画和高频纹理。可先用静态渐变/色调面，不需要图片背景。
- **玻璃表面**：优先使用 `surface`/`surfaceContainer` 基础色加有限透明度；必要时采用低半径模糊，且提供不模糊的稳定后备。背景越复杂，玻璃面板越不透明。
- **边缘与高光**：细描边（outlineVariant 低透明度）、顶部微弱高光、柔和阴影；同屏卡片避免多层重叠和夸张反射。
- **层级**：大卡片、事件卡、筛选芯片采用不同表面容器色/阴影层级，不靠无限增加模糊强度区分。
- **色彩**：继承 Material 3 动态色与 medTimer 品牌语义。已完成/待处理/延迟/警告颜色需要在亮暗主题均有足够对比，且不能只靠色相传达。
- **圆角与间距**：建立有限的形状档位（如小、中、大、胶囊）与 4/8dp 基础间距体系，保持列表紧凑与触达舒适之间平衡。
- **动效**：状态变化使用短促、可中断、低幅度的淡入/形变/位置过渡；尊重系统减少动态效果偏好，避免每个卡片持续呼吸或视差。
- **实现原则**：先评估 Material 3 现有 Surface、Card、tonal elevation、shape、container colors 是否足够；若 Compose/Android 版本存在稳定可用的模糊 API，再做小范围试验。性能不达标时无损降级为纯色/透明表面。

### 4.4 可访问性和健康应用可读性

- 确保文本、图标、状态标识对背景有足够对比；关键服药信息不放在低透明层或背景模糊区域。
- 重要动作提供明确文本标签或 TalkBack 描述；图标按钮最小触控目标按 Android 无障碍基线设计（通常不低于 48dp）。
- 字体缩放时允许卡片扩高和内容换行；不要固定高度截断药品名/剂量/时间。
- 支持深色主题、动态颜色和系统对比偏好；对玻璃材质禁用/降级后仍保持完整信息与层级。
- 动效使用 Compose 的系统动画缩放设置，动效不能作为提醒状态唯一传达方式。

## 5. 建议实施计划

### 阶段 0：基线与参考确认（约 0.5–1 天）

- 记录当前概览页及底部导航的手机/平板、亮/暗主题基线截图及已有测试结果。
- 通过 Ghost Downloader Android APK/官方演示补齐实际移动端截图观察（首页、卡片、详情、导航、设置）；标注哪些结论来自公开 release notes，哪些是目测假设。
- 和产品所有者确认视觉方向：偏暖/冷色、背景色、玻璃强度、首页信息摘要内容；底部导航默认采用手机端浮动液态玻璃胶囊，大屏保留自适应导航轨道。
- 明确 Android 版本覆盖与测试设备档位；当前项目 `minSdk = 28`，需设计兼容降级。

**交付物：**现状/参考截图板、确认后的主界面线框稿、设计决策记录。

### 阶段 1：设计令牌与静态原型（约 1–2 天）

- 在不动业务的前提下，制定颜色、圆角、间距、描边、阴影、模糊强度和动效时长变量。
- 在 `:core:ui` 扩展必要的共享主题/玻璃表面基础组件；概览专用组件及底部浮动导航外观适配留在相应 UI 层。
- 使用现有 Preview/合成样例准备“正常提醒、已完成、空状态、警告、选择模式、底部导航未选中/选中”关键画面。
- 比较纯 M3 surface、轻透明无模糊、受限模糊三种方案；先确定低端设备性能与可读性优先的默认样式，并验证胶囊导航的 inset、悬浮间距、内容避让和导航栏点击区域。

**验收：**正常/警告/选择状态一眼可辨；亮暗主题、动态色与无动态色均成立；不需要新增依赖即可完成初版。

### 阶段 2：概览页视觉实现（约 2–4 天）

- 优先改顶部区、周选择器、筛选条、提醒事件卡、手动记录 FAB 的视觉表面和布局；底部栏改为浮动玻璃胶囊，保留概览/药品/统计现有目标及选中状态。
- 在 `AppNavigation` / NavigationSuite 现有边界内选择可测试的呈现方式；优先使用可控的自定义 navigation item/container 外观，不更换 Navigation Component 或路由体系。
- 复用现有 callbacks、screen state、test tags、事件行为、滚动/日期切换动效及警告组件语义；导航测试标签和目的地同步保持。
- 将玻璃效果限制在摘要/顶部浮层、导航胶囊和少数交互层，提醒列表底层使用稳定不透明度较高的卡片，确保药物信息清晰。
- 不改变 Navigation graph、事件数据来源或提醒业务逻辑；若需调整状态数据，独立列出并评估后再做。

**验收：**原有操作路径行为一致；主要信息完整；底部导航呈浮动玻璃胶囊且选中态清晰；屏幕缩窄/横屏/大字体时不重叠；列表末项、手动记录入口和系统手势区域均不被导航遮挡。

### 阶段 3：验证、打磨和发布准备（约 1–2 天）

- 执行 `./gradlew assembleDebug`、相关 `:feature:ui` 单元测试与 UI 测试、`./gradlew lint`；根据仓库构建环境分阶段确认。
- 在 API 28/Android 12+ 与近期系统至少各验证一次，覆盖亮暗色、动态色、字体放大、减少动画、平板/横屏和空数据状态。
- 验证浮动导航的系统栏/手势 inset、三项点击目标、TalkBack 语义、横屏适配，以及滚动内容和 FAB 与导航胶囊之间的安全间距。
- 对低端设备/大列表关注帧时长、过度重组、模糊离屏缓冲与滚动性能；必要时关闭 blur 或缩小应用区域。
- 由 medTimer 维护者检查健康提醒语义与品牌/开源许可边界，再决定是否推广到药品列表、统计、设置页面。

**验收：**full/foss 变体都可构建；关键已有交互回归通过；没有新增未验证依赖；玻璃效果关闭时布局与对比度仍合格。

### 阶段 4：按需扩展（另行评估）

- 抽取可复用的卡片、玻璃表面、状态标签、导航样式令牌到 `:core:ui`。
- 按用户反馈逐页应用，不强求所有页面玻璃化；优先复用组件而非复制视觉代码。
- 如需更广泛改造现有 XML 页面，再依据逐屏 Compose 迁移约定单独规划，不与概览改造混做。

## 6. 主要风险及缓解

| 风险 | 影响 | 缓解措施 |
|---|---|---|
| 玻璃透明/模糊削弱服药信息可读性 | 高 | 重要文字放在不透明或高不透明表面；基于对比度验证；确保关闭 blur 时信息层级不变 |
| 实时模糊增加耗电、掉帧或重组成本 | 中高 | 控制应用范围与半径；避免滚动列表逐行大模糊；实机测量；提供无模糊降级 |
| 视觉更新意外影响现有行为及 UI 自动化 | 中高 | 保持 state/callback/navigation 与测试标签；跑相关测试并检查原流程 |
| 动态色导致品牌色或状态语义漂移 | 中 | 仅装饰层使用动态色；状态语义使用明确的主题映射；兼测静态方案 |
| 大字体/小屏/横屏布局溢出 | 中 | 避免固定高度；按窗口宽度自适应；做代表性设备预览及实机验证 |
| 参考项目截图不足、误读交互 | 中 | 先补充官方 APK/视频或维护者确认；区分事实与设计推测，不宣称像素级复刻 |
| 新增依赖或追逐实验性系统特效 | 中 | 首期不加依赖；先使用 Compose/M3 原生能力；需依赖时先验证维护状态、许可、版本与 minSdk 影响 |
| 健康提醒界面过度装饰、重要操作被弱化 | 高 | 设计评审以提醒识别速度、操作正确性优先；装饰只服务层级，不遮挡状态和操作 |

## 7. 测试与质量清单

### 功能回归

- 日期选择、周切换、提醒列表加载/滚动、筛选及选择模式。
- 标记已服、延迟、编辑/查看、批量操作、手动记录剂量。
- 电池优化/精确提醒警告的显示、关闭与跳转。
- 空状态、未来日期/模拟事件、长药品名、剂量说明和错误/异常状态。

### 视觉/设备矩阵

- Light / Dark；动态颜色启用/关闭；Android 8/9 兼容路径与 Android 12+ 动态色设备。
- 100% 与较大系统字体；小屏、常规屏、平板/横屏；系统栏、手势导航、键盘/输入场景。
- TalkBack 语义顺序、状态播报、按钮描述、触控区域。
- 关闭模糊或透明效果的退化方案；长列表滚动与低端设备性能。

### 工程验证

- `./gradlew assembleDebug`
- `./gradlew testFossDebugUnitTest` 与 `./gradlew testFullDebugUnitTest`（或至少受影响模块测试，合并前按项目要求补全）
- `./gradlew lint`
- 对新增/改动的仪器 UI 测试按 AGENTS.md 运行指定测试，不在本地跑完整仪器测试套件。

## 8. 需要在实施前确认的问题

1. 首页范围首期仅为概览内容、底部浮动液态玻璃导航和必要的 FAB 避让；药品列表、统计、设置是否扩展另行确认。
2. 是否坚持“尽可能贴近 Ghost Downloader 安卓截图”，还是只借鉴其 Compose/M3 信息组织并形成 medTimer 自有视觉？推荐后者，避免复制资产与不适配的布局。
3. 液态玻璃强度偏好：微妙半透明（推荐，默认可读）还是明显背景模糊/高光？
4. 是否可以接受在不同 Android 版本和性能等级下自动降级玻璃效果？推荐接受，以保证可读性和性能。

## 9. 调研来源

- Ghost Downloader 3 官方仓库 README：<https://github.com/XiaoYouChR/Ghost-Downloader-3>
- Ghost Downloader 3 v4.4.0 官方发布说明（Compose + Material 3 重写、任务卡片/详情/设置交互变化）：<https://github.com/XiaoYouChR/Ghost-Downloader-3/releases/tag/v4.4.0>
- Ghost Downloader 3 v4.6 官方发布与 Android 改进概览：<https://newreleases.io/project/github/XiaoYouChR/Ghost-Downloader-3/release/v4.6>
- medTimer 代码库依据：`AGENTS.md`、`docs/guidelines/jetpack-compose.md`、`:app` 的 `AppNavigation.kt`、`:feature:ui` 的概览界面与 `:core:ui` 的 `MedTimerTheme` / 配色实现（以当前工作区代码为准）。

## 10. 结论

medTimer 已经具备逐步实现该方向的大部分基础，不需要先做全项目技术迁移。建议的低风险路线是：**补齐真实参考截图 → 确定设计令牌 → 对概览页和底部浮动导航制作低/中两档玻璃原型 → 只改展示层并复用现有状态与交互 → 验证可读性、性能、无障碍和两种 flavor → 根据反馈扩展。**

液态玻璃应作为少量、受控的层次材质，而不是全屏透明化；Ghost Downloader 的价值在原生 Compose/M3、任务信息层次、固定可预测动作和渐进展开，而非照搬下载器内容布局。最终判断标准是用户能更快看清并正确处理提醒，而不是视觉特效强度。

---

## 11. 实施记录（2026-12-09）

第一版按本计划落地，范围限定在**概览首页视觉 + 手机端浮动底部导航**；未改动导航图、ViewModel/state-holder、提醒业务逻辑，也未改变大屏 Navigation Rail。

### 已实现

- **共享玻璃容器**：新增 `:core:ui` 的 `GlassSurface`（半透明竖向渐变、顶部亮边、柔和阴影，按亮/暗主题调整透明度）及 `glassCardColor()`，供概览卡片和导航胶囊复用。
- **浮动液态玻璃底栏**：手机（宽度 < 600dp）使用自定义 `FloatingGlassNavigationBar` 胶囊，保留概览/药品/统计三个目标、选中态、点击行为与原有 `nav_*` 测试标签；系统手势区与导航栏 inset 已计入布局，并为内容预留底部空间。宽度 ≥ 600dp 时仍使用 Navigation Rail。
- **概览页**：新增柔和渐变+顶部主色光晕背景；顶栏改为透明；周选择器与筛选行合并为玻璃卡片；提醒事件卡改为 24dp 圆角半透明玻璃卡；原有列表、滑动切日、筛选、选择模式、FAB 和警告逻辑不变。

### 代码位置

| 位置 | 变更 |
|---|---|
| `core/ui/.../component/GlassSurface.kt` | 新增玻璃容器与卡片底色 |
| `app/.../FloatingGlassNavigationBar.kt` | 新增浮动玻璃底栏与导航项定义 |
| `app/.../AppNavigation.kt` | 手机/大屏两种导航布局共用 NavHost；手机使用浮动底栏 |
| `feature/ui/.../overview/OverviewScreen.kt` | 渐变背景、玻璃周/筛选卡 |
| `feature/ui/.../overview/OverviewEventItem.kt` | 事件卡玻璃化与圆角 |
| `feature/ui/.../overview/OverviewTopBar.kt` | 概览顶栏透明 |
| `core/ui/.../component/SelectableCard.kt` | 新增可选 `shape` 参数，默认行为不变 |

### 验证结果

- `:app:compileFossDebugKotlin`：通过。
- `assembleDebug`（foss + full 两个 flavor）：通过。
- `:core:ui:testDebugUnitTest`、`:feature:ui:testFossDebugUnitTest`、`:app:testFossDebugUnitTest`：通过。
- `:app:lintFossDebug`、`:feature:ui:lintFossDebug`、`:core:ui:lintDebug`：通过。
- 构建环境：Windows + JDK 21（Temurin）+ Android SDK Platform 37.1，Gradle 9.9.3。
- 模拟器 `Medium_Phone_API_37.0` 实测：概览亮/暗主题、`Medicine` 页、`Analysis` 页、横屏（自动切换 Navigation Rail）、130% 与 200% 字体缩放。
- 实测发现：`Modifier.shadow` 作用于大面积半透明玻璃形状时，在该模拟器渲染成一块硬边偏移矩形；已移除玻璃容器的投影，仅保留顶部亮边与描边。200% 字体下原有周选择器（固定 36dp 日期格）出现星期文字重叠，属于既有日期条限制；底部导航三个标签在 200% 下仍可完整显示。
- 仪器化导航用例：`:app:connectedFossDebugAndroidTest` 指定 `BasicUITest#basicUITest` 通过（1 个测试，0 失败），覆盖 `navigation.toOverview()` / `toMedicines()` / `assertMedicinesShown()`。
- **尚未完成**：未运行完整仪器化测试套件；未做真机性能测量。

### 视觉验收截图（模拟器）

| 概览（亮色，测试数据） | 概览（暗色） |
|---|---|
| ![概览亮色](screenshots/seeded.png) | ![概览暗色](screenshots/dark.png) |

| 药品页与浮动导航 | 横屏 Navigation Rail |
|---|---|
| ![药品页](screenshots/medicines.png) | ![横屏](screenshots/landscape.png) |

### 后续建议

1. 在真机上复核玻璃明暗对比和底部胶囊的悬浮感；如需要投影，优先用低透明度绘制而不是 `Modifier.shadow`。
2. 处理 200% 字体下周选择器的重叠（可考虑固定字体缩放上限、改为两行日期条或让日期格自适应宽度）。
3. 根据视觉反馈微调玻璃透明度/边框/光晕强度，再决定是否把同一套令牌推广到药品、统计和设置页。
4. 运行完整的仪器化导航用例矩阵，确认两种布局下的选中态和返回行为。

---

## 12. 第二轮实施记录：导航栏对齐 Ghost Downloader 液态玻璃（2026-12-09）

第一轮底栏虽然已浮动，但在模拟器上仍偏“不透明灰底胶囊”，与 Ghost Downloader Android 截图中“高透、内嵌灰色玻璃选中药丸、背景透色/模糊”的观感差距明显。第二轮只针对底栏材质与背景承托，不改变导航目标、选中态语义、测试标签或内容避让。

### 12.1 参考结论

- Ghost Downloader 的底栏是**覆盖在内容上的高透玻璃**：背景卡片/文字被模糊后透出，外圈只有一条很亮的细边，没有大面积实色。
- 选中项是**比栏体更灰、更实的玻璃药丸**，不是高饱和主色块；图标保持主色，标签加深。
- 背景必须已有内容或颜色层次，玻璃才有东西可以“透”；纯浅灰背景会让任何玻璃退化成实色板。

### 12.2 本轮改动

- **共享 `GlassSurface`**：新增 `tint`、`fillAlphaScale`、`sheenAlphaScale` 参数；增加左上到右下的高光 sheen 和斜向白色描边。概览周/筛选卡保持原有强度，底栏使用更低填充和更弱 sheen。
- **底栏材质**：亮色使用接近白色的清透面板（填充约 0.42、sheen 0.6），暗色使用抬升的烟灰面板（约 0.52）；保留亮边、暗边和圆角胶囊轮廓。
- **选中态**：改为亮色浅灰玻璃 / 暗色抬升烟灰玻璃的内嵌药丸，带细白边和 200ms 填充/颜色过渡；选中图标用 primary，标签用 onSurface/SemiBold，未选中项保持透明。
  - 第二版反馈后，选中药丸改为**与外层同心**的整圆角：外层高度 68dp/半径 34dp，内边距 7dp，内层半径 27dp，不再用 20dp 的小圆角。
- **真正的悬浮**：手机壳层不再绘制独立色带/色池，改用与页面底部一致的 `surfaceContainerLow`；底栏直接悬浮在页面背景上，不再出现“实心页脚”色块。
- **暗色文字对比**：底栏文字不再依赖主题的 `onSurfaceVariant`，暗色模式显式使用白色/高透明白，选中标签为纯白，未选中为 82% 白，避免小字与深色玻璃混在一起。
- **不伪造模糊内容**：第一轮曾用模糊卡片装饰垫在底栏下，实际观感像一块实心灰雾；现已移除。真实内容的背景模糊（而非装饰）仍需后续用图形层或经验证的玻璃库实现。
- **调试包 ID**：`app/build.gradle.kts` 增加 `debugApplicationIdSuffix` 的可选 Gradle 属性覆盖；本轮用
  `./gradlew :app:assembleFullDebug -PdebugApplicationIdSuffix=.glass` 生成 `com.futsch1.medtimer.glass`，与手机上原有的
  `com.futsch1.medtimer` 并存。`app/src/debug/AndroidManifest.xml` 将调试包桌面名改为 “MedTimer Glass”，避免两个图标混淆。

### 12.3 本轮验证

- `:app:assembleFullDebug`（`-PdebugApplicationIdSuffix=.glass`）：通过。
- `:core:ui:lintDebug`、`:feature:ui:lintFossDebug`、`:app:lintFossDebug`：通过。
- `:app:connectedFullDebugAndroidTest` 指定 `BasicUITest#basicUITest`（API 37 模拟器，orchestrator）：通过。
- 模拟器 Light / Dark、概览与药品页目视检查：底栏呈高透玻璃，选中药丸与未选中项可辨，药品页选中态与目的地同步，内容仍保持在底栏上方。
- 真机（Xiaomi 15 / Android 17，无线 ADB）安装 `com.futsch1.medtimer.glass` 复核暗色：底栏悬浮在页面背景上、无独立色带，标签为白色、选中药丸可见；原 `com.futsch1.medtimer` 及其数据未改动。调试包使用合成数据。

### 12.4 视觉验收截图

| 概览（亮色，悬浮底栏） | 概览（暗色，悬浮底栏） |
|---|---|
| ![概览亮色第三轮](screenshots/final2_light.png) | ![概览暗色第三轮](screenshots/final2_dark.png) |

| 药品页与浮动选中态 |
|---|
| ![药品页第三轮](screenshots/final2_medicines.png) |

| 真机暗色（空数据） | 真机暗色（合成数据） |
|---|---|
| ![真机暗色空数据](screenshots/phone_dark_empty.png) | ![真机暗色合成数据](screenshots/phone_dark_seeded.png) |

### 12.5 待办

1. **真机复核**：暗色下已通过无线 ADB 安装 `.glass` 包确认悬浮底栏、白色标签和选中药丸；亮色、动态色、200% 字体和横屏仍待真机复核。
2. 概览已通过第 13 节的 `LocalBottomBarInset` 让内容穿栏；药品/统计仍保持预留 padding，后续可按需扩展。
3. 真实背景模糊已在第 13 节通过 Apache-2.0 Backdrop 库接入；本节保留为第二版历史。
4. 200% 字体周选择器重叠仍待处理。

---

## 13. 第三轮实施记录：接入 Backdrop 真玻璃（2026-12-09）

### 13.1 依据与许可

- 查 Ghost Downloader v4.6.6 APK 的 `assets/licenses/liquid-bottom-bar.txt`：其底栏渲染/动效改编自 BiliTools 的 `liquidtabs`（GPL-3.0），底层引用 **Kyant0 / AndroidLiquidGlass 2.0.0**；APK 同时带 `AndroidLiquidGlass-Apache-2.0.txt`。
- 该库现名 **Backdrop**，Maven Central `io.github.kyant0:backdrop`，**Apache-2.0**，与 medTimer 的 MIT 兼容；FlClash 的底栏是 Flutter `prism_ui`（GPL-3.0）+ 自定义 shader，不是同一个控件，视觉同源是 iOS 26 液态玻璃底栏。
- 决策：**不复制 Ghost 的 GPL 改编代码**，使用 Apache-2.0 的 Backdrop 库和其 Apache-2.0 catalog 示例重写。新增依赖：
  - `io.github.kyant0:backdrop:2.0.1`（2.0.2 要求 compileSdk 37.2；项目为 37.1）
  - `io.github.kyant0:shapes:1.2.1`
- 许可：根目录新增 `NOTICE`，完整 Apache-2.0 文本在 `docs/third-party/backdrop-apache-2.0.txt`。

### 13.2 实现

- 将 Apache-2.0 Backdrop catalog 的 `LiquidBottomTabs`、`LiquidBottomTab`、`DampedDragAnimation`、`InteractiveHighlight`、`DragGestureInspector` 适配到 `app/.../liquid/`，文件头保留版权/许可说明。
- `AppNavigation` 用 `rememberLayerBackdrop()` 捕获页面内容层；底栏通过 `drawBackdrop` 采样真实背景，使用 `vibrancy + blur(8dp) + lens(24dp)`，选中 lens 支持滑动/拖拽，并保留 `nav_*` 测试标签和 `Role.Tab` 选中语义。
- 选中项改为 `selectable(selected=...)`，修复仪器测试对 `Selected=true` 的断言。
- 概览页通过 `floatingNavBarInset()` 让列表/FAB 为底栏让位，内容可以真正滚到栏后由 Backdrop 模糊；药品/统计仍保持预留 padding，避免一次性改动所有滚动容器。
- 事件卡显式设置 `contentColor`（未选中 `onSurface`、选中 `onSecondaryContainer`）。半透明自定义卡底色无法通过 `contentColorFor()` 推导，暗色模式下曾回退成黑色文字；现在不再依赖隐式回退。
- 底栏规格：64dp 高、21dp 水平边距、4dp 内边距、24dp 图标、`labelSmall`；不再有独立页脚色带。
- API 降级由库处理：API 31 以下无 RenderEffect 模糊，API 33 以下无 AGSL 折射；底栏 tint 透明度按能力分档（33+ 0.34、31–32 0.45、以下 0.82），仍保留悬浮形态和文字对比。
- Apache-2.0 文本同时放入 `app/src/main/assets/licenses/`，随 APK 分发；仓库根目录 `NOTICE` 与 `docs/third-party/backdrop-apache-2.0.txt` 保留来源说明。

### 13.3 本轮验证

- `:app:assembleFullDebug`（`.glass`）：通过。
- `:core:ui:lintDebug`、`:feature:ui:lintFossDebug`、`:app:lintFossDebug`：通过。
- `:core:ui:testDebugUnitTest`、`:feature:ui:testFossDebugUnitTest`、`:app:testFossDebugUnitTest`：通过。
- `BasicUITest#basicUITest`（API 37 模拟器）：通过；期间修复了选中语义和 `onTabSelected` 重复导航。
- 模拟器亮/暗色、内容穿栏目视检查通过。
- 真机（Xiaomi 15 / Android 17）已通过无线 ADB（`192.168.3.10:34443`）安装最新 `.glass` 包；暗色空数据概览、药品页选中态和切页通过。真机首轮出现过选中药丸色散彩边，关闭 chromatic aberration 后复测消失。
- 真机反馈暗色概览提醒项黑字后，事件卡改为显式 contentColor；模拟器暗色合成数据复核为正白字。

### 13.4 视觉验收截图（模拟器，Backdrop）

| 亮色内容穿栏 | 暗色内容穿栏 |
|---|---|
| ![Backdrop 亮色穿栏](screenshots/backdrop_layout.png) | ![Backdrop 暗色穿栏与白字](screenshots/emulator_cards_dark3.png) |

| 药品页选中药丸 | 真机暗色（概览） | 真机暗色（药品） |
|---|---|---|
| ![Backdrop 药品页](screenshots/backdrop_medicines.png) | ![真机 Backdrop 概览](screenshots/backdrop_phone2.png) | ![真机 Backdrop 药品](screenshots/backdrop_phone_med2.png) |

### 13.5 待办

1. 真机暗色已复核；亮色/动态色、内容穿栏滚动手感、200% 字体和横屏 Navigation Rail 仍待实机验证。
2. API 28/31/33 降级路径、拖拽切换和 TalkBack 语义仍需实机验证。
3. 观察 Backdrop 全屏捕获的滚动帧率；如表层过重，先缩小捕获层或降低 blur/lens。
4. 若药品/统计也需要内容穿栏，复用 `floatingNavBarInset()` 给对应滚动容器补底部 padding。

---

**说明：**本文为调研、计划与实施记录，不代表所有真机/性能/无障碍矩阵已完成。估时为工程规划粗估，实际取决于参考材料、交互范围和测试设备可用性。
