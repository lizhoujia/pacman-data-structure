# 吃豆人（数据结构课程设计，Java 版）

在教师提供的框架上实现 `src/ds/` 中的数据结构，让游戏完整运行。

## 运行

需要 Java 8 或以上版本。以下命令都在项目根目录执行，否则找不到背景音乐。

```bash
mkdir -p bin && javac -encoding UTF-8 -d bin $(find src test -name '*.java')
```

启动游戏：

```bash
java -cp bin app.Game
```

运行测试：

```bash
java -cp bin ds.DsTest
java -cp bin model.RuleTest
```

## 操作

| 按键 | 作用 |
|---|---|
| 方向键或 W A S D | 移动，按住可以连续走 |
| Z | 撤销上一步 |
| P 或空格 | 暂停、继续 |
| M | 静音 |

吃完所有豆子获胜。每局有 3 条命，被幽灵碰到减一条，回到起点继续，豆子和得分保留；用完则本局结束，得分进入排行榜。

## 数据结构与功能

| 文件 | 数据结构 | 在游戏中的用途 |
|---|---|---|
| `MyLinkedList` | 单链表 | 保存豆子，吃掉时删除，统计剩余数量 |
| `MyGraph` | 图（邻接表）、BFS | 幽灵寻找最短路径 |
| `MyQueue` | 链式队列 | BFS 使用 |
| `MyTree` | 二叉搜索树 | 技能树，统计节点数、深度、叶子数 |
| `MySort` | 冒泡排序 | 得分从高到低排列 |
| `MySearch` | 二分查找 | 在降序的得分中查找 |
| `MyStack` | 链式栈 | 按 Z 撤销移动 |

课程设计报告在 `doc/` 目录。
