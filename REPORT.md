# 任务一报告：World of Zuul 代码结构分析与命令体系重构

> 工程：`world-of-zuul-1-template`（`cn.edu.whut.sept.zuul`，13 个类；命令对象化完成时 11 个，Day 1 新增 `Item` 与 `LookCommand`。另含 `package-info.java` 与 8 个测试类、21 个用例）
> 源码规模：原始模板 341 行；完成 Javadoc 标注、命令对象化与 look 增量后约 1000 行（含注释与空行，按 UTF-8 统计）
> 内容：重构前基线、重构后的命令体系、重构过程、`look` 增量、测试与验证
> 结论：重构前，命令分派是 `Game.processCommand()` 里的 if-else 硬编码，新增命令必须修改 `Game`，违反开闭原则。该缺陷已在提交 `e25498c` 中以命令模式改造：抽象 `Command` + 工厂注册表 + `GameContext`，并用 golden 输出逐字节验证行为不变。

阅读顺序按重构后的调用链走：`Main → Game → Parser → CommandWords → Command → GameContext → Room`。重构前的结构见附录 A。

---

## 一、类清单与职责（重构后）

| # | 类 | 职责（一句话） | 关键成员 / 方法 | 依赖 |
|---|----|----------------|-----------------|------|
| 1 | `Main` | 程序入口，只做两件事：注入输出流创建 `Game`、调用 `play()` | `main(String[])` | `Game` |
| 2 | `Game` | 装配房间迷宫、命令注册表、上下文与解析器，驱动主循环 | `parser`、`context`；`play()`、`createRooms()`、`printWelcome()` | `Parser`、`GameContext`、`CommandWords` |
| 3 | `GameContext` | 命令与循环共享的状态：当前房间、输出通道、命令词表、结束标志 | `currentRoom`、`out`、`commands`、`finished`；`get/setCurrentRoom()`、`print()`、`println()`、`commandWords()`、`finish()` | `Room`、`CommandWords` |
| 4 | `Parser` | 读一行、切前两个词、交注册表查表构造命令 | `commands`、`reader`；`getCommand()` | `CommandWords`、`Command` |
| 5 | `Command` | 可执行命令的抽象基类，只携带第二词，声明 `execute(GameContext)` | `secondWord`；`getSecondWord()`、`hasSecondWord()`（protected）、`execute()`（abstract） | `GameContext` |
| 6 | `GoCommand` | `go` 命令：按方向移动；缺参数、无出口、成功三种结局 | `execute()` | `GameContext`、`Room` |
| 7 | `HelpCommand` | `help` 命令：打印帮助与命令词表（每词后两个空格） | `execute()` | `GameContext`、`CommandWords` |
| 8 | `QuitCommand` | `quit` 命令：无参数时结束游戏，带参数时只提示 | `execute()` | `GameContext` |
| 9 | `UnknownCommand` | 未注册命令的统一提示，取代旧的 `null` 哨兵 | `execute()` | `GameContext` |
| 10 | `LookCommand` | `look` 命令：打印房间描述、出口与物品清单 | `execute()` | `GameContext`、`Room`、`Item` |
| 11 | `CommandWords` | 命令词 → 命令工厂的注册表，插入顺序决定 help 顺序 | `registry`；`create()`、`words()` | `Command` 及其子类 |
| 12 | `Room` | 房间：描述 + 出口表 + 物品列表，负责描述、出口查询与物品增查 | `description`、`exits`、`items`；`setExit()`、`getExit()`、`addItem()`、`getItems()`、`getLongDescription()` | `Room`（自关联）、`Item` |
| 13 | `Item` | 物品：单词名称、一句话描述、正整数重量，不可变 | `name`、`description`、`weight`；三个 getter | 无 |

一句话概括：`Main` 只负责启动；`Game` 只负责装配与循环；`GameContext` 集中状态与输出；`Parser` 把文本变成命令，`CommandWords` 把命令词变成命令对象，`Command` 子类各自执行；`Room` 与 `Item` 是纯数据。

---

## 二、类间关系（重构后）

```mermaid
classDiagram
    class Main
    class Game {
        -Parser parser
        -GameContext context
        +Game(PrintStream)
        +play()
        -createRooms() Room
        -printWelcome()
    }
    class GameContext {
        -Room currentRoom
        -PrintStream out
        -CommandWords commands
        -boolean finished
        +getCurrentRoom() Room
        +setCurrentRoom(Room)
        +print(String)
        +println(String)
        +commandWords() Collection
        +isFinished() boolean
        +finish()
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser(CommandWords)
        +getCommand() Command
    }
    class Command {
        <<abstract>>
        -String secondWord
        #getSecondWord() String
        #hasSecondWord() boolean
        +execute(GameContext)
    }
    class GoCommand
    class HelpCommand
    class QuitCommand
    class UnknownCommand
    class LookCommand
    class CommandWords {
        -Map registry
        +create(String, String) Command
        +words() Collection
    }
    class Room {
        -String description
        -HashMap exits
        -List items
        +setExit(String, Room)
        +getExit(String) Room
        +addItem(Item)
        +getItems() List
        +getLongDescription() String
    }
    class Item {
        -String name
        -String description
        -int weight
    }

    Main ..> Game : 创建并启动
    Game *-- Parser : 持有
    Game *-- GameContext : 持有
    Game ..> CommandWords : 装配
    GameContext --> Room : currentRoom
    Parser ..> CommandWords : 查表
    CommandWords ..> Command : 工厂创建
    Command <|-- GoCommand
    Command <|-- HelpCommand
    Command <|-- QuitCommand
    Command <|-- UnknownCommand
    Command <|-- LookCommand
    Room --> Room : exits 0..*
    Room o-- Item : items 0..*
```

读图要点：

- `Game` 与 `Parser`、`GameContext` 是**组合**：两者都在构造函数里 `new`，生命周期与 `Game` 一致。
- `Game` 与 `Room` 是**关联**（经 `GameContext.currentRoom`）：`Game` 只在 `createRooms()` 里创建房间并连边，房间的归属是 `exits` 图本身，换房间只是换引用，不构成"整体—部分"的组合。
- `CommandWords` 对 `Command` 是**工厂依赖**：注册表存的是构造器引用，`create()` 时按命令词 `new` 出具体子类；`Command` 的 5 个子类通过继承共享 `secondWord` 与 `execute` 契约。
- `Command` 与 `GameContext` 是**参数依赖**：命令只拿到上下文，不依赖 `Game`，因此可以脱离主循环单测。
- `Room o-- Item`：物品列表由房间持有，但物品本身独立（将来可被 `take` 到玩家身上）。
- `Room --> Room`：`exits` 的键是方向、值是另一个 `Room`，构成有向图。

---

## 三、问题 1：一条 `go east` 从键盘到换房间，经过了哪几个对象？

参与对象：`System.in` / `Scanner`（常驻 `reader` 与临时 `tokenizer`）、`Parser`、`CommandWords`、`GoCommand`、`Game`、`GameContext`、`Room`（两个实例：`outside`、`theater`）。

| 步 | 调用点 | 发生了什么 |
|----|--------|-----------|
| 0 | 终端 | 玩家键入 `go east` + 回车，字符进入标准输入流 |
| 1 | `Main.main` | `new Game(System.out)` → `Game` 构造函数 |
| 2 | `Game` 构造函数 | `new CommandWords()` 登记命令；`createRooms()` 建 5 个房间并返回 `outside`；`new GameContext(outside, out, commands)`；`new Parser(commands)` |
| 3 | `Main.main` | 调 `game.play()` → `printWelcome()` 经 `context` 打印欢迎语与起点房间描述 |
| 4 | `Game.play()` | `while (!context.isFinished())` 进入循环，调 `parser.getCommand()` |
| 5 | `Parser.getCommand()` | 打印 `> `，`reader.nextLine()` 取回整行 `"go east"` |
| 6 | `Parser.getCommand()` | 临时 `Scanner tokenizer` 切出 `word1="go"`、`word2="east"`；第三个词及以后丢弃 |
| 7 | `CommandWords.create("go", "east")` | `registry.get("go")` 拿到 `GoCommand::new`，`apply("east")` 构造命令对象 |
| 8 | `Game.play()` | 拿到 `Command`（实际是 `GoCommand`），调 `execute(context)`——动态分派到 `GoCommand.execute` |
| 9 | `GoCommand.execute()` | `hasSecondWord()` 为 true，`getSecondWord()` 得 `"east"` |
| 10 | `GoCommand.execute()` | `context.getCurrentRoom().getExit("east")` 查 `Room.exits`，返回 `theater` |
| 11 | `GoCommand.execute()` | `context.setCurrentRoom(theater)` 完成换房间；`context.println(theater.getLongDescription())` 打印新房间 |
| 12 | `Game.play()` | `context.isFinished()` 仍为 false，回到循环开头 |

### 口头版（30 秒，不看代码）

> `Parser` 从标准输入读到 `go east`，切成两个词，把首词交给 `CommandWords` 查表；注册表用 `GoCommand::new` 造出一个携带 `"east"` 的命令对象。命令回到 `Game.play()` 的循环，调用 `execute(context)`，动态分派到 `GoCommand`；它从上下文取当前房间，用 `"east"` 查出口表，找到 `theater` 后写回上下文并打印新房间的描述。`Game` 全程不判断命令种类，只负责"读一条、执行一条"。

重构前的同一链路见附录 A.3，可以对照看 `Game.processCommand()` 的 if-else 是如何消失的。

---

## 四、问题 2：Parser 和 CommandWords 为什么要分成两个类？

### 分开的理由

1. **职责不同**：`Parser` 管输入与语法——从哪读、怎么切、怎么构造 `Command`；`CommandWords` 管领域词汇——游戏认识哪些动词、每个动词对应哪个命令类。一个是基础设施，一个是游戏规则。
2. **变化原因不同（单一职责）**：换输入方式（GUI、网络、回放脚本、测试注入）只改 `Parser`；增删命令只改 `CommandWords`。合并后两类互不相干的改动挤在同一处，回归风险变大。
3. **可测试性**：`CommandWords.create()` 与 `words()` 是纯函数，不依赖 `System.in`，可以直接断言（`CommandWordsTest` 就是这么做的）。`Parser` 一构造就绑定标准输入，单测必须重定向 `System.in`；若把词表并进去，连"查表"这个最简单的测试也被拖进 IO 环境。
4. **可复用**：词表同时服务于解析（`create`）和帮助展示（`words` → `HelpCommand`），将来 GUI 生成按钮、命令工厂注册也要这份清单。放在 `CommandWords` 里，一份数据多处使用。
5. **`Parser` 已经在做太多事**：读一行、切词、查表、造对象；再把词表塞进来，`Parser` 会变成输入层的小型上帝类。

### 合并成一个会怎样

- 词表变成 `Parser` 的私有集合，帮助信息要么继续硬编码，要么让 `Parser` 再开一个"打印命令"的方法——`Parser` 同时是读取器、切词器、词典、帮助文案生成器。
- 任何"加一个命令词"的改动都会触碰负责输入基础设施的类，改动面与风险面不对等。
- 想在不碰 `System.in` 的情况下测试词表，做不到；想换输入源，得连词表一起搬。
- 解析器会同时知道"输入怎么来"和"游戏认识什么"，两类知识的边界消失。

### 重构后的状态

`CommandWords` 已从 `String[]` 白名单变成注册表：它既认词，也负责造出对应的命令对象。这样"哪些词合法"与"每个词做什么"不再分居两处——合法性与行为都挂在同一个注册项上，新增命令只改一个文件的一行。

---

## 五、问题 3：加一个命令要改几处？

### 5.1 重构前：2 个类、3 处修改

| # | 位置 | 改什么 | 不改的后果 |
|---|------|--------|-----------|
| 1 | `CommandWords` 的 `validCommands` 数组 | 加 `"look"` | 首词校验失败，`Parser` 返回命令词为 null 的 `Command`，打印 `I don't know what you mean...` |
| 2 | `Game.processCommand()` | 加一个 `else if (commandWord.equals("look"))` 分支 | 命令被认作合法但无分支命中，**静默无任何反应** |
| 3 | `Game` 类中 | 新增 `private void look(Command command)` 方法 | 没地方写逻辑；每加一个命令，`Game` 就多一个方法 |

当时的实测证据：只往白名单里加 `"look"`、不改 `Game`，运行结果两次提示符之间没有任何输出——命令合法却被吞掉。

若 `look` 要真正看到物品，当时还要改 `Room`（加物品字段与访问器）、`Game.createRooms()`（填充物品）；若引入背包，还要新建 `Player` 并把 `currentRoom` 挪过去。这正是任务书点名的设计缺陷。

### 5.2 重构后：1 个类 + 1 行注册，`Game` 零改动

Day 1 加 `look` 的实际改动：

1. 新增 `LookCommand.java`（61 行，含 Javadoc）；
2. `CommandWords` 构造器里加一行：`registry.put("look", LookCommand::new);`
3. `HelpCommandTest` 的期望字符串从 `go  quit  help  ` 改为 `go  quit  help  look  `（help 输出合法变化）；
4. golden 基线更新为 `out/golden-look.txt`。

**`Game.java` 的 `git diff` 为空**——这是"新增命令只需 1 个类 + 1 行注册"最直接的证据。`processCommand` 的 if-else 链已经不存在了。

### 5.3 任务书点名的设计缺陷（重构前）

1. **违反开闭原则（OCP）**：新增一种命令 = 修改已有类 `Game`，命令无法作为独立单元添加。
2. **双源真相**：白名单管"哪些词合法"，`processCommand` 管"每个词干什么"，靠人工同步；漏改任一处会分别造成"不认识"或"静默无反应"。
3. **`Game` 是上帝类**：建迷宫、主循环、命令分派、三条命令的具体实现、当前房间状态全压在一个类里。
4. **没有扩展点与上下文对象**：`Command` 是纯字符串容器，没有 `execute()`，命令拿不到统一状态，无法独立测试。
5. **`Command`/`Parser` 硬编码"两个词"**：命令语法被写死。

---

## 六、重构过程

### 6.1 为什么选 `execute(GameContext)` 返回 `void`

三个候选：

| 方案 | 形态 | 问题 |
|------|------|------|
| A | `void execute(Game game)` | 命令要调用 `Game` 的私有方法，得把 `goRoom`/`quit` 提升为 public，命令依赖 `Game` 全部内部结构；`Game` 构造绑定 `System.in`，命令无法单测；还形成 `Command → Game → Command` 的循环依赖 |
| B | `void execute(GameContext context)` | 多一个上下文类，但命令只依赖窄接口，可脱离主循环测试 |
| C | `CommandResult execute()` | 结果对象要携带文本、换房、结束标志，等于把上下文换个名字再由 `Game` 解释，分派逻辑绕回来；撤销、回放、网络同步才值得 |

选 **B**。代价是引入 `GameContext`，收益是命令可独立测试；`quit` 通过 `context.finish()` 表达，主循环条件变成 `while (!context.isFinished())`，不再需要 `processCommand` 的 boolean 返回值，也没有引入结果类型。

### 6.2 迁移顺序：每一步都可运行

`Command` 一旦变成抽象类，旧 `processCommand` 依赖的 `getCommandWord()` / `isUnknown()` 就编译失败，因此"先写空实现、逐个填"的做法会让中间几个提交跑不起来。实际采用的顺序是：

1. **`2b78725` 抽出 `GameContext`**：房间状态与输出从 `Game` 移出，仍走旧 `processCommand`，输出不变；
2. **`e25498c` 命令对象化**：一次性切换 `Command` 抽象化、4 个命令子类、注册表、`Parser` 与 `Game.play`，删除 `processCommand`/`goRoom`/`quit`/`printHelp`——因为类型换了，新旧体系无法共存，只能整批切换；
3. **`2763e45` 落实 null 契约**：构造器与 setter 补 `Objects.requireNonNull`；
4. **`19dbbd6` 测试**：6 个测试类、14 个用例。

每一提交都满足：`javac -Xlint:all` 0 警告、`mvn -o test` 全绿、游戏可运行。

### 6.3 如何保证行为不变

- 重构前打标签 `before-command-refactor`；
- 用同一组 10 行输入（空行、`look`、`help`、`go`、`go nowhere`、`go east`、`go west`、`quit now`、`GO`、`quit`）分别跑 tag 版本与新版本；
- `fc /b golden.txt new.txt` 输出 `no differences encountered`，两个文件哈希相同。

`look` 之后输出**合法变化**（help 多一个词、look 不再报"无法识别"），新的基线另存为 `out/golden-look.txt`，并在提交信息里注明"行为变更"，避免被误认为回归。

### 6.4 量化效果

| 指标 | 重构前 | 重构后 |
|------|--------|--------|
| `Game.java` 行数 | 240 | 124 |
| `Game` 中的命令分派 | `processCommand` if-else 链 + `goRoom`/`quit`/`printHelp` | 无（只剩装配、循环、欢迎语） |
| 命令实现位置 | `Game` 的 3 个私有方法 | 5 个命令类，各自独立 |
| 测试数量 | 0 | 21 |

---

## 七、Day 1 增量：`Item` 与 `look`

### 7.1 四个定死的设计决定

| 决定 | 取值 | 理由 |
|------|------|------|
| 物品名是否允许空格 | 只允许单词（`cookie`、`book`） | 继续复用"命令词 + 第二词"语法，`take cookie` 无需改 `Function<List<String>, Command>`；`Item` 构造器会拒绝含空白的名称 |
| 重量类型 | `int`，正整数，单位约定 | 不需要浮点；将来 `items` 命令要统计总重 |
| 物品列表顺序 | `ArrayList`，插入序 | 输出可预测，测试稳定 |
| 空房间 `look` 输出 | `There is nothing here.` | 先定死，测试才能逐字节断言 |

### 7.2 `look` 输出格式

```text
You are outside the main entrance of the university.
Exits: east south west
There is nothing here.
```

有物品时，第二段换成一行：

```text
Items here: cookie (1), book (3)
```

第一段始终是 `Room.getLongDescription()`（描述 + 出口），第二段按物品插入顺序列出名称与重量。

### 7.3 证据

- `Game.java` 在该提交中零改动；
- `help` 输出合法变为 `go  quit  help  look  `；
- 新基线 `out/golden-look.txt` 与旧基线的差异仅两处：`look` 的输出、`help` 的词表。

---

## 八、测试与验证

### 8.1 测试清单（8 个测试类、21 个用例）

| 测试类 | 用例数 | 覆盖点 |
|--------|--------|--------|
| `GoCommandTest` | 3 | 缺参数 / 无出口 / 成功移动并更新当前房间 |
| `QuitCommandTest` | 2 | 无参结束；`quit now` 只提示不结束 |
| `HelpCommandTest` | 1 | 逐字节校验两个空格、末尾两个空格 |
| `UnknownCommandTest` | 1 | 提示文案 |
| `CommandWordsTest` | 4 | 已注册 / 未注册 / null 首词 / 顺序与只读 |
| `GameContextTest` | 3 | `finish()` 置位、`setCurrentRoom` 生效、null 参数 |
| `RoomTest` | 4 | 增查、只读视图、插入顺序、`addItem(null)` |
| `LookCommandTest` | 3 | 空房间、有物品、两次执行顺序稳定 |

断言都是行为级：输出逐字节比较（`System.lineSeparator()` 兼容平台）、状态用 `assertSame`/`assertTrue`、异常用 `assertThrows`。`Parser` 未纳入单测：它绑定 `System.in`、提示符直接写标准输出，属后续可改进点。

### 8.2 测试输出

```text
[INFO] Tests run: 21, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### 8.3 golden 对比

- 重构前后：`fc /b` 无差异，哈希一致；
- 加入 `look` 后：差异仅限 `look` 输出与 `help` 词表，属功能变更，新基线 `out/golden-look.txt`。

---

## 九、下一步

1. `back` 命令：在 `GameContext` 里维护房间历史栈，支持逐层回退；
2. 引入 `Player`：承载当前房间与背包，`GameContext` 暴露 `getPlayer()`，`currentRoom` 逐步迁入 `Player`；
3. `take` / `drop` / `items`：物品名保持单词，继续复用第二词语法；
4. 每个新命令都按"新增命令类 + 注册一行 + 测试"的方式落地，`Game` 不再改动。

---

## 附录 A：重构前的基线

以下内容描述重构前的结构，保留用于对照；行号与命名以原始模板为准。

### A.1 类清单（重构前 6 个类）

| # | 类 | 职责（一句话） | 关键成员 / 方法 |
|---|----|----------------|-----------------|
| 1 | `Main` | 程序入口，只做两件事：`new Game()`、`game.play()` | `main(String[])` |
| 2 | `Game` | 游戏总控：建房间迷宫、跑主循环、if-else 分派命令，并持有当前房间 | `currentRoom`、`parser`；`processCommand()`、`goRoom()`、`quit()`、`printHelp()` |
| 3 | `Parser` | 读一行、切前两个词、委托白名单校验首词、构造 `Command` | `getCommand()`、`showCommands()` |
| 4 | `Command` | 命令值对象，只装命令词与第二词 | `isUnknown()`、`hasSecondWord()` |
| 5 | `CommandWords` | 合法命令词白名单 + 打印词表 | `isCommand()`、`showAll()` |
| 6 | `Room` | 房间描述 + 出口表 | `setExit()`、`getExit()`、`getLongDescription()` |

### A.2 类间关系（重构前）

```mermaid
classDiagram
    class Game {
        -Room currentRoom
        -Parser parser
        +play()
        -processCommand(Command) boolean
        -goRoom(Command)
    }
    class Parser {
        -CommandWords commands
        +getCommand() Command
        +showCommands()
    }
    class Command {
        -String commandWord
        -String secondWord
        +isUnknown() boolean
    }
    class CommandWords {
        -String[] validCommands$
        +isCommand(String) boolean
        +showAll()
    }
    class Room {
        -String description
        -HashMap exits
    }

    Game *-- Parser
    Game --> Room : currentRoom
    Game ..> Command : 消费
    Parser *-- CommandWords
    Parser ..> Command : 创建
    Room --> Room : exits
```

### A.3 一条 `go east` 的调用链（重构前）

| 步 | 调用点 | 发生了什么 |
|----|--------|-----------|
| 0 | 终端 | 键入 `go east` + 回车 |
| 1 | `Main.main` | `new Game()` → 构造函数建 5 个房间、`currentRoom = outside`、`new Parser()` |
| 2 | `Game.play()` | 打印欢迎语，进入 `while (!finished)` |
| 3 | `Parser.getCommand()` | 打印 `> `，读一整行，临时 `Scanner` 切出两个词 |
| 4 | `CommandWords.isCommand("go")` | 遍历 `validCommands`，命中返回 true |
| 5 | `Parser.getCommand()` | `new Command("go", "east")` 返回 |
| 6 | `Game.processCommand()` | `isUnknown()` 为 false，`getCommandWord()` 得 `"go"`，命中 `else if` 分支 |
| 7 | `Game.goRoom()` | `getSecondWord()` 得 `"east"`，`currentRoom.getExit("east")` 返回 `theater` |
| 8 | `Game.goRoom()` | `currentRoom = nextRoom`，打印新房间长描述 |
| 9 | `Game.play()` | `finished` 仍为 false，继续循环 |

当时的口头版：`Parser` 切词并让 `CommandWords` 验词，`Command` 只装两个字符串回到 `Game`，由 `processCommand` 的 if-else 决定调用 `goRoom`；`goRoom` 查出口表并替换 `currentRoom`。**关键点：`Command` 只是数据，"这词能不能用"在 `CommandWords`，"这词干什么"在 `Game.processCommand`——知识被拆到了两处。**
