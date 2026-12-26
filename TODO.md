# 功能 TODO

> 对照 TaCZ 1.1.8 源码核对（`block.*`、`item.GunSmithTableItem` / `DefaultTableItem`、`client.renderer.block.GunSmithTableRenderer`、`client.renderer.item.GunSmithTableItemRenderer`、`resource.index.CommonBlockIndex`、`client.resource.index.ClientBlockIndex`、`resource.pojo.data.block.*` 等）。
> 范围仅为数据驱动的自定义工作台方块（`gun_smith_table` 与 `workbench_a/b/c`）；标靶、标靶矿车、雕像等硬编码方块与实体，以及交互方块后打开的 screen 当前不做。
> PR 命名与顺序参照 CGC 前 50 个 PR（如 `Projectile-skeleton` → `Projectile-runtime-impl` 等）：先骨架/API，再实现，最后修正与兼容。
> **本 TODO 仅作后续规划参考，不代表固定 PR 划分。** 开始任何一项前，需与维护者重新对齐本次 PR 范围，并对照 TaCZ 1.1.8 确认功能与行为后再动手；必要时可调整拆分与顺序。
> 按长任务开发规范拆分 PR：一个 PR 可包含多个 commit，但避免单个 PR 混入多个功能域，或把框架与实现混做；每个 PR 需阶段性测试并补齐对应文档。
> 实现中发现需要与 CGC 本体对齐但 CGC 尚无的能力时，暂停该部分并统一询问维护者意见，不要自行用临时方案收尾。

## 资产约束

- TaCZ 1.1.8 原资产为 **CC-BY-NC-ND-4.0**，禁止拷贝或改写其任何资源文件（含默认枪包中的 `display/blocks`、`geo_models/block`、`textures/block/uv`、`textures/gui`、`sounds/block` 等）
- 本模组自带资产只能使用 CGC 的 **CC-BY-SA-4.0** 占位文件（如 `customgun:textures/blank_128x128.png`、`white_*.png` 及 `sounds.json` 占位事件），或自建等效的 CC-BY-SA 占位文件；方块状态、物品模型所需的非美术 JSON（如 `builtin/entity`、原版粒子贴图占位）可自行编写
- 真实模型/贴图由外部资源包通过 `cgc_display/blocks`、`cgc_models` 与对应数据包提供；缺少资源时沿用现有渲染器的缺失材质/无模型回退
- 不内置 TaCZ 默认 `tacz_default_gun` 的工作台 index/data/display 与相关默认配方美术资产

## 已完成（不再单列 PR）

- 工程骨架：`core` / `forge-compat` 模块与 `CgcBlock` / `CgcBlockClient` / `CgcBlockForge` / `CgcBlockForgeClient` 初始化入口
- CGC 本体已提供、addon 直接复用（不单列 PR）：
  - 方块资源读取与网络同步：`cgc_index/blocks`、`cgc_data/blocks`、`cgc_display/blocks`（兼容旧 `index/blocks`、`data/blocks`、`display/blocks`），`BlockIndex` / `BlockData` / `BlockDisplay`、`RecipeFilterData`、`SyncDataType.BLOCK_INDEX` / `BLOCK_DATA`、客户端 `ClientBlockIndexInstance`（`ModelObject` / `BedrockModel`）及 `ResourceApi` / `ClientResourceApi` 查询接口
  - 工作台配方：`TableRecipe` / `TableRecipeSerializer` / `TableResult` / `TableIngredient`、`customgun:table_recipe` 与旧 `tacz:gun_smith_table_crafting` 注册、`RecipeResultType`、`RecipeData`
  - 方块物品接口与旧名常量：`IBlock` / `IBlockDataAccess` / `BlockDataAccessor` / `BlockProperty`、`ItemTypeTag`（`workbench_212`/`workbench_111`/`workbench_211`/`workbench_121` 及旧名 `gun_smith_table`/`workbench_a`/`workbench_b`/`workbench_c`）；CGC `ItemType` 中的对应项已标 `@Deprecated`，addon 需自建同类枚举
  - 客户端通用：`SlotModel`、`ModelObject`、`IBlockEntityWithoutLevelRenderer` / `BlockEntityWithoutLevelRenderer`、`IItemBEWLR`、`_ItemTransforms`；`RenderConfig.BLOCK_ENTITY_TRANSLUCENT` 等配置项已存在但标 `@Deprecated(forRemoval = true)`

## 等待 CGC 前置（未列入当前 PR 顺序）

- **旧枪包 `recipe_filters` 目录兼容**：TaCZ 1.1.8 默认包使用 `data/<namespace>/recipe_filters/`（复数），而 CGC `RecipeFilterDataManager` 仅扫描 `cgc_recipe_filters/` 与 `recipe_filter/`（单数，`DataFolderName.RECIPE_FILTER_OLD1 = "recipe_filter"`）；旧枪包的工作台 index 会因引用的 filter 找不到而导致 `BlockIndexInstance` 校验失败，index 整体失效。需 CGC 修正旧路径或确认迁移方案，在此之前旧 TaCZ 资源包的工作台无法通过 CGC 资源校验
- **旧 `BlockId` NBT 键与旧注册 id 兼容**：使用 CGC `BlockDataAccessor` 时物品 NBT 键为 `block_rl`（`BlockPropertyTag.BLOCK_LOCATION`），而 TaCZ 1.1.8 物品/配方输出使用 `BlockId`；同时 `BlockIndexInstance` 直接以 `block_location`/旧 `id`（如 `tacz:workbench_a`）查询物品注册表，CGC 目前没有旧命名空间映射。若要与 `BlockDataAccessor` 一起完整兼容旧数据，需要 CGC 本体支持；否则由 addon 物品覆写 `getBlockLocation`/`setBlockLocation` 等方式兼容。开始兼容代码前先与维护者确认归属与排期
- **`BlockData` 的 tab `icon`**：CGC `_RecipeGroupData` 只解析 `id`/`name`，TaCZ 的 `tabs` 还包含 `icon`（带 NBT 的 ItemStack）。该项只被 future 的 screen 消费，当前不做；若后续补 screen，需先在 CGC 本体补齐 `icon` 解析

## 待完成（按预计 PR 顺序，开始前需重新对齐）

### 1. `Block-skeleton` — 自定义工作台方块与物品注册骨架

- 新增 addon 自己的 `ItemType` / `ItemTypeTag`：`WORKBENCH_212`（旧名 `gun_smith_table`）、`WORKBENCH_111`（`workbench_a`）、`WORKBENCH_211`（`workbench_b`）、`WORKBENCH_121`（`workbench_c`），注册名统一使用 `cgcblock:` 前缀（旧命名空间兼容见“对照发现，待确认”）
- 使用 CGC `IRegistrarFactory` 注册：
  - `ModBlocks`：4 个方块（抽象基类 + 1x1x1、2x1x1、1x2x1 三种形态；`workbench_212` 与 `workbench_211` 均为 2x1x1）；状态字段 `FACING` 及可选的 `PART`（`BedPart`）/ `HALF`（`DoubleBlockHalf`）
  - `ModBlockEntities`：单个 `GunSmithTableBlockEntity` 类型绑定以上 4 个方块，持有并同步方块索引 id（Block location）
  - `ModItems`：4 个 `GunSmithTableItem`（`BlockItem` 子类，实现 CGC `IBlock` + `BlockDataAccessor`）；`workbench_212` 使用锁定默认 id 的旧默认物品实现（对应 TaCZ `DefaultTableItem`）
  - 在 `forge-compat` 中通过 `CustomGun.getRegistrarFactory()` 创建注册器并在模组构造阶段 `registerAll` 接线
- 占位资源与语言：4 个方块的 blockstate / block model / item model JSON（`builtin/entity` 与原版粒子贴图占位，自建 CC-BY-SA JSON）、`block.cgcblock.*` 基础语言键
- 本 PR 仅保证注册、构造与数据字段可编译通过，不实现放置、掉落与渲染

### 2. `Block-runtime-impl` — 放置、多方块、方块实体与掉落

- 方块属性：`SoundType.WOOD`、`strength(2.0F, 3.0F)`、`noOcclusion`、`PushReaction.DESTROY`、`RenderShape.ENTITYBLOCK_ANIMATED`（按 CGC 跨版本写法维护）
- 放置与多方块逻辑（对照 TaCZ `GunSmithTableBlockA/B/C`）：
  - 1x1x1 与 1x2x1 使用水平反方向朝向，2x1x1 使用顺时针朝向；1x2x1 校验上方可替换且在世界边界内，2x1x1 校验相邻格可替换且在世界边界内
  - `setPlacedBy` 创建另一半并同步 `FACING` / `PART` / `HALF`；`updateShape` 在一半被破坏或替换时移除另一半；`playerWillDestroy` 处理创造模式拆半时的另一半移除（`UPDATE_SUPPRESS_DROPS` + 破坏粒子）
  - `isRoot` / `getRootPos` / `parseRotation`（各形态朝向旋转公式与 TaCZ 一致）
  - `getCloneItemStack` 返回带方块索引 id 的物品；放置时从物品拷贝方块索引 id 到方块实体
- 方块实体：方块索引 id 的 `saveAdditional` / `load`（缺省回退默认工作台 id）、`getUpdateTag` / `getUpdatePacket` 客户端同步、`setPlacedBy` 写入；`getRenderBoundingBox`（覆盖多格模型范围）
- 物品数据：`BlockItemBuilder` 或等价助手（按 `IBlock` 写入方块索引 id）；`GunSmithTableItem` 的 id 读写走 `BlockDataAccessor` / `BlockProperty`；默认工作台物品锁定其索引 id
- 掉落：4 个方块的 loot table（`copy_nbt` / 对应版本 `copy_custom_data` 从方块实体复制方块索引 id 到物品；2x1x1 仅 foot、1x2x1 仅 lower 掉落），拾取/镐取时保留 id；创造模式拆半不重复掉落
- 本 PR 不接入 `MenuProvider` / `use` 打开菜单（随 screen 暂缓，见“明确不做”）

### 3. `Block-item-impl` — 物品名称、Tooltip 与创造模式标签

- `GunSmithTableItem.getName`：按物品的方块索引 id 查询 `ResourceApi.getBlockIndexInstance`，使用 `BlockIndex.getNameLang()` 作为名称；索引缺失或无效时回退 `super.getName`
- 物品堆叠上限：按 `BlockIndex.getMaxStackSize()` 实现（是否对齐该字段见“对照发现，待确认”）
- Tooltip：
  - 新增 `BlockTooltip`（core）与 `ClientBlockTooltip`（client），显示 `BlockIndex.getTooltipLang()` 的多行文本（灰色）
  - 从 `ClientResourceApi.getGunpackInfo(blockLocation.getNamespace())` 追加枪包信息（名称/版本/描述/作者/许可证/日期，样式与 CGC 其他物品 Tooltip 保持一致）
  - 注册客户端 Tooltip 组件工厂；高级 Tooltip 显示方块位置 id（沿用 CGC 的 `AppendResourceLocationInTooltip` 开关或与维护者确认独立配置）
  - 索引缺失、Tooltip 键缺失时不崩溃，只显示可用的部分
- 创造模式标签页：新增 addon 标签页（或按维护者意见并入 CGC 标签页），遍历 `ResourceApi.getAllBlockIndexInstance()`，按 `slotSort` 排序，过滤 `hideInGame`，为每个索引构造带方块索引 id 的 ItemStack
- 语言文件补齐基础名称/提示/配置键

### 4. `Block-render-impl` — 方块与物品渲染

- 配置：新增 addon 客户端配置 `ENABLE_BLOCK_ENTITY_TRANSLUCENT`（默认 `false`；CGC 的 `RenderConfig.BLOCK_ENTITY_TRANSLUCENT` 已标 `@Deprecated(forRemoval = true)`，不建议依赖）及对应语言/文档
- 方块实体渲染器 `GunSmithTableRenderer`（对照 TaCZ `client.renderer.block.GunSmithTableRenderer`）：
  - 按方块实体的索引 id 查询 `ClientResourceApi.getClientBlockIndexInstance`，取 `ModelObject` 与贴图；索引/模型缺失时跳过渲染
  - 仅根方块渲染；应用 `translate(0.5, 1.5, 0.5)`、绕 Z 旋转 180°、按形态 `parseRotation(FACING)` 绕 Y 旋转
  - 按配置选择 `entityTranslucent` / `entityCutout`；`shouldRenderOffScreen` 为 `true`
- 物品渲染器 `GunSmithTableItemRenderer`（对照 TaCZ `client.renderer.item.GunSmithTableItemRenderer`，走 CGC `IBlockEntityWithoutLevelRenderer` / `BlockEntityWithoutLevelRenderer`）：
  - 从 `IBlock` 获取索引 id，查询 `ClientBlockIndexInstance`；按 `BlockDisplay.getItemTransforms()` 对当前 `ItemDisplayContext` 应用物品变换
  - 应用与方块一致的 `translate(0.5, 1.5, 0.5)` + Z 轴 180° 旋转，`entityTranslucent` 渲染
  - 索引/模型缺失时回退 CGC `SlotModel` + 缺失贴图（对照 TaCZ 的缺失材质回退），不崩溃
- 注册：在 `forge-compat` 客户端阶段注册方块实体渲染器（`EntityRenderersEvent.RegisterRenderers`）并通过 `IClientItemExtensions` / CGC `IItemBEWLR` 模式接入物品渲染器；新增 Forge 客户端平台 API 按 CLAUDE.md 报备确认是否需要 compat 包装
- 资源：补齐 4 组占位 blockstate/model/item model JSON；缺贴图/缺模型回退语义与现有渲染器一致
- 验证：4 种方块放置朝向与多格模型位置、物品在 GUI/第一人称/第三人称/掉落物/展示框中的变换、缺资源回退、半透明配置开关

### 5. `Block-compat` — 旧数据与资源包兼容（范围需先确认）

- 在维护者确认归属后，补旧数据兼容：
  - 物品/方块实体/掉落表对 TaCZ `BlockId` 旧 NBT 键的读写兼容（与 CGC `block_rl` 并存或按 CGC 前置结论处理）
  - 旧 `tacz:workbench_a/b/c`、`tacz:gun_smith_table` 索引 id 到 addon 注册名的映射（若需要）
  - 旧枪包 `recipe_filters` 目录问题在 CGC 侧修复后的回归测试
- 资源包/数据包示例：提供最小工作台资源格式说明或测试用占位数据（不引入 TaCZ 美术资产），确认外部包按 `cgc_index/blocks`、`cgc_data/blocks`、`cgc_display/blocks` 能正确加载名称、Tooltip 与模型
- 若维护者确认 CGC 统一处理旧兼容，本项可缩减为只做验证与文档

### 6. `Block-docs` — 文档补全

- 补 addon 架构文档：`docs/architecture/core/` 与 `docs/architecture/client/` 下的方块注册、物品数据、资源读取、渲染与配置说明
- 更新 `docs/architecture/Home.md`、core/client `Home.md` 导航与 API 索引
- 检查是否需要维护 `Term Translation` 中的工作台术语（如 `workbench_212/111/211/121`）
- 若前序 PR 已随实现补齐文档，本项可取消

## 明确不做（当前范围）

- **交互方块后打开的 screen 及相关界面链路**：`GunSmithTableScreen`、TaCZ GUI 贴图与按钮、配方列表/搜索/按手持物品过滤、预览模型、枪包信息面板、缩放/链接按钮、`GunPackList`，以及与其绑定的 `GunSmithTableMenu`、`Block.use` 打开界面、`ClientMessageCraft` / `ServerMessageCraft` 合成请求与同步（当前无 screen 时不可达，随 screen 一并暂缓；原因：TaCZ GUI 资产为 CC-BY-NC-ND-4.0）
- JEI 工作台配方界面 `GunSmithTableCategory`（依赖 GUI 贴图，随 screen 暂缓）
- KubeJS 工作台配方扩展（当前 Block Addon 未引入 KubeJS，是否单独立项待确认）
- 标靶方块 `TargetBlock` / `TargetBlockEntity` / `TargetRenderer`（红石输出、击倒复位、命中音效与伤害提示）
- 标靶矿车 `TargetMinecart` / `TargetMinecartItem` / `TargetMinecartRenderer`
- 雕像方块 `StatueBlock` / `StatueBlockEntity` / `StatueRenderer`（含客户端粒子、放枪/取枪交互）
- `InteractKeyTextOverlay` 交互键 HUD 提示、`PreventsHotbarEvent` 等屏幕/UI 事件
- TaCZ `BlockRayTrace` / `BULLET_IGNORE_BLOCKS` / `AmmoHitBlockEvent` 等子弹方块交互（CGC 本体已有自己的穿透/受弹方块体系）
- 弹药盒 `AmmoBoxItem` 等非工作台内容（CGC 本体已实现）
- 除工作台以外的其他自定义方块类型

## 对照发现，待确认（未列入上述 PR）

- **注册名与旧资源兼容**：addon 方块/物品注册使用 `cgcblock:workbench_*` 还是保留旧 `tacz:workbench_*` / `gun_smith_table` 命名？`BlockIndex` 的 `block_location`/旧 `id` 直接查注册表，如要兼容旧枪包需确定注册名、映射或 CGC 侧支持
- **物品 NBT 键**：CGC `BlockDataAccessor` 使用 `block_rl`，TaCZ 使用 `BlockId`；旧配方 `nbt` 输出与旧存档是否需要兼容、由 CGC 本体还是 addon 实现，需确认（见“等待 CGC 前置”）
- **`workbench_212` 命名**：CGC `ItemTypeTag.WORKBENCH_212` 对应旧 `gun_smith_table`，而 TaCZ 1.1.8 注释将其记为 2x1x1（与 `workbench_b` 同尺寸）；是否以 CGC 命名为准、`212` 是否为笔误，需确认
- **`stack_size` 语义**：TaCZ `GunSmithTableItem` 固定 `stacksTo(1)`，解析但未使用 `BlockIndex.stackSize`；CGC `BlockIndex` 已解析 `max_stack_size`，addon 物品是否按索引动态堆叠需确认
- **默认工作台 id 与缺省回退**：TaCZ 使用 `DefaultAssets.DEFAULT_BLOCK_ID`（`tacz:gun_smith_table`）并在方块实体无 id 时回退；CGC 没有对应 `DEFAULT_BLOCK_ID` 常量，addon 需定义默认工作台索引 id（建议 `cgcblock:workbench_212`）并确认索引缺失/无效时的名称与渲染回退策略
- **是否内置占位工作台数据**：不自带 index/data/display 时，首次启动物品走缺失材质回退、已放置方块无模型；是否需要内置 CC-BY-SA 占位定义（自建简单模型 + 占位贴图）以便开箱可测试，需确认
- **`BlockIndexInstance` 校验依赖 filter**：CGC 要求 `BlockData.filter` 指向的 `RecipeFilterData` 存在且有效，否则整个索引失效（名称/Tooltip/模型都不可用）；该行为与旧 `recipe_filters` 路径兼容问题共同影响旧资源包（见“等待 CGC 前置”）
- **CGC 废弃常量**：`ItemType.WORKBENCH_*`、`RenderConfig.BLOCK_ENTITY_TRANSLUCENT`、`AUTO_SELECT_GUN_SMITH_TABLE_FILTER` 等在 CGC 本体标 `@Deprecated(forRemoval = true)`，addon 已按自建枚举/配置处理；若后续 CGC 移除会影响其他模组需同步确认
- **Screen 相关前置**：`BlockData.tabs` 的 `icon` 未解析、`RecipeFilterData` 目前只被 `BlockIndexInstance` 校验使用；后续若恢复 screen，需要按 screen 方案重新拆分菜单/合成网络链路并补 CGC 前置
- **TaCZ 1.1.8 交互键 tag**：TaCZ 默认包有 `data/tacz/tags/blocks/interact_key/whitelist.json` 包含工作台，CGC 的交互键配置/标签体系是否需要 addon 在资源中追加工作台，随交互 HUD/screen 一并确认
