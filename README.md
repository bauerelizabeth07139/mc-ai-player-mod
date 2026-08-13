# MC AI Player Mod

Minecraft Forge 模组，让 AI 控制真实玩家角色。AI 会根据当前模式自主决策并执行生存或建造任务。

## 特性

### AI 控制模式
- **生存模式 (SURVIVAL)**: AI 自主管理玩家的生存需求，包括进食、采集资源、合成工具、战斗、探索和击败末地龙
- **建造模式 (BUILDING)**: AI 自动规划并建造各种建筑结构

### 智能决策系统
- 基于优先级的任务系统：食物 > 安全 > 合成 > 挖矿 > 探索 > Boss
- 自动状态监控（生命值、饥饿值、物品栏）
- 动态目标选择与路径规划
- 避免卡死的智能传送机制

### 配置系统
- AI 行动速度倍率：1.0x（可调 0.1-5.0）
- 建造范围：64 格
- 挖矿范围：32 格
- AI 决策间隔：5 ticks（1 tick = 50ms）
- 可独立开关：战斗、建造、探索行为

### 多实例支持
- 支持多个玩家同时被 AI 控制
- 每个玩家拥有独立的 AI 控制器实例
- 使用 WeakHashMap 管理控制器生命周期

### 建筑模板
AI 在建造模式下可以建造以下 10 种建筑：

1. **木桥** (Bridge) - 5x1x3
2. **农田** (Farm Plot) - 3x1x3
3. **堡垒** (Fortification) - 7x4x3
4. **灯塔** (Lighthouse) - 3x10x3
5. **集市摊位** (Market Stall) - 5x3x3
6. **天空平台** (Sky Platform) - 7x1x7
7. **石屋** (Stone House) - 5x4x3
8. **地下基地** (Underground Base) - 7x4x11
9. **瞭望塔** (Watchtower) - 5x3x5
10. **木屋** (Wooden Cabin) - 5x3x3

## 命令

| 命令 | 说明 | 权限 |
|------|------|------|
| `/ai start <mode>` | 启动 AI 控制，模式：`survival` 或 `building` | 管理员 |
| `/ai stop` | 停止当前玩家的 AI 控制 | 管理员 |
| `/ai mode <mode>` | 切换 AI 模式 | 管理员 |
| `/ai status` | 查看 AI 状态（模式、生命值、饥饿值） | 管理员 |
| `/ai list` | 列出所有被 AI 控制的玩家 | 管理员 |

## 安装

1. 安装 Minecraft Forge（推荐 1.20.1）
2. 下载模组 jar 文件
3. 将 jar 文件放入 `.minecraft/mods/` 文件夹
4. 启动游戏即可

## 配置

模组使用 Forge 配置系统，可在游戏内修改或编辑 `config/mcaiplayer-server.toml`：

```toml
# AI Player Configuration

# AI 行动速度倍率（1.0 = 正常速度）
aiSpeedMultiplier = 1.0

# 建造最大范围（方块数）
buildingRange = 64

# 挖矿最大范围（方块数）
miningRange = 32

# AI 决策间隔（ticks，20 = 1秒）
tickInterval = 5

# 启用战斗行为
enableCombat = true

# 启用建造行为
enableBuilding = true

# 启用探索行为
enableExploration = true
```

## 依赖

- Minecraft 1.20.1
- Forge 47.2.0+
- Java 17+