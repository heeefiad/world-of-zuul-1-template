# 软件工程实践一报告：World of Zuul 的结构分析与功能扩充

本工程基于 World of Zuul 模板，完成的工作包括代码注释、命令体系重构、功能扩充与单元测试。原始模板含 6 个类、341 行源码；当前含 19 个类（连同 `package-info.java` 共 20 个源码文件）、1747 行源码。14 个测试类、49 个测试用例全部通过。功能上完成了 `look`、`back`、`Player` 与 `take/drop/items`、`eat`，并补齐了教材练习 7-20、7.12.2、7-34 的要求。

## 一、原始代码分析（重构前基线）

### 1.1 类与职责

| 类 | 职责 |
|----|------|
| `Main` | 程序入口，创建 `Game` 并调用 `play()` |
| `Game` | 创建房间与解析器，运行主循环，用 if-else 分派命令，保存当前房间 |
| `Parser` | 读取一行输入，切出前两个词，经 `CommandWords` 校验后创建 `Command` |
| `CommandWords` | 保存合法命令词数组，提供合法性判断与词表打印 |
| `Command` | 只保存命令词和第二词的值对象 |
| `Room` | 保存描述与出口表，提供出口查询和长描述 |

### 1.2 类图

```mermaid
classDiagram
    class Main
    class Game {
        -Room currentRoom
        -Parser parser
        +play()
        -processCommand(Command) boolean
        -goRoom(Command)
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
        +showCommands()
    }
    class Command {
        -String commandWord
        -String secondWord
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class CommandWords {
        -String[] validCommands$
        +isCommand(String) boolean
        +showAll()
    }
    class Room {
        -String description
        -HashMap exits
        +setExit(String, Room)
        +getExit(String) Room
        +getLongDescription() String
    }

    Main ..> Game
    Game *-- Parser
    Game --> Room : currentRoom
    Game ..> Command
    Parser *-- CommandWords
    Parser ..> Command
    Room --> Room : exits
```

### 1.3 一条 `go east` 的执行过程

`Main.main` 创建 `Game`。`Game` 构造器调用 `createRooms()` 创建 5 个 `Room` 并设置出口，`currentRoom` 指向 `outside`；随后创建 `Parser`，`Parser` 构造时创建 `CommandWords` 并绑定 `System.in`。

`Game.play()` 打印欢迎信息后进入循环，调用 `Parser.getCommand()`。该方法打印提示符并读取整行 `go east`，用临时 `Scanner` 切出 `go` 和 `east`，经 `CommandWords.isCommand("go")` 校验为合法命令后，返回 `new Command("go", "east")`。

`Game.processCommand` 先用 `isUnknown()` 确认命令词非空，再将首词与 `"go"` 比较，命中后调用 `goRoom`。`goRoom` 取出第二词 `east`，通过 `currentRoom.getExit("east")` 在 `exits` 哈希表中查到 `theater`，把 `currentRoom` 指向 `theater`，并打印新房间的长描述。主循环随后等待下一条命令。

### 1.4 Parser 与 CommandWords 分开的原因

`Parser` 负责输入层：从哪里读、如何切词、如何构造 `Command`。`CommandWords` 负责词表：哪些命令词合法，以及向 `help` 提供命令列表。二者变化原因不同，输入方式变化只影响 `Parser`，命令词增删只影响 `CommandWords`。

分开后 `CommandWords` 不依赖标准输入，可以直接进行单元测试；`Parser` 的构造器绑定 `System.in`，单独测试不方便。若合并为一个类，输入读取、切词、词表与帮助文本会集中在同一类中，更换输入方式时还要迁移词表。

原始拆分并不彻底。`CommandWords` 由 `Parser` 私有持有，`Game` 只能通过 `parser.showCommands()` 间接使用；合法命令词记录在 `CommandWords`，各命令词的执行分支记录在 `Game.processCommand`，两处需要人工保持同步。

### 1.5 新增命令的成本（重构前）

以 `look` 为例，最少需要修改两处：在 `CommandWords.validCommands` 中增加 `"look"`，在 `Game.processCommand` 中增加 `else if (commandWord.equals("look"))` 分支；具体行为还需在 `Game` 中新增一个私有方法。

只向 `validCommands` 增加 `"look"` 而不修改 `Game` 时，输入 `look` 后两次提示符之间没有任何输出。该命令词通过了合法性校验，但没有对应分支，因而被静默忽略。若 `look` 需要显示房间物品，还要给 `Room` 增加物品列表与访问方法，并在 `Game.createRooms()` 中放置物品。`Parser` 只切前两个词，`Command` 也只有两个字符串字段，超过两个词的命令无法表达。

原始设计的问题可归结为五点：新增命令必须修改 `Game`，违反开闭原则；命令词表与分派分支是两份需要同步的信息；`Game` 同时承担建房间、主循环、命令分派与命令实现，职责过重；`Command` 只有数据没有行为，命令无法单独测试；命令参数固定为两个词，语法不易扩展。

> 教材图 7-1 中的 5 个类（`Parser`、`CommandWord`/`CommandWords`、`Command`、`Room`、`Game`）属于教材 zuul-bad 与 zuul-with-enums 示例，并非本工程结构。本报告类图均依据本工程代码绘制。

## 二、命令体系重构

### 2.1 方案

`Command` 改为抽象类，保留第二词及 `protected` 的 `getSecondWord()`、`hasSecondWord()`，新增抽象方法 `public abstract void execute(GameContext context)`。命令词由子类身份和注册表键表示，删除 `commandWord` 字段、`getCommandWord()` 与 `isUnknown()`；未知命令由 `UnknownCommand` 表示，不再使用 `null` 标记。

`CommandWords` 由 `String[]` 改为 `LinkedHashMap<String, Function<String, Command>>`，以命令词为键、以接收第二词的工厂为值。`create(word, secondWord)` 查表创建命令，未注册时返回 `UnknownCommand`。使用 `LinkedHashMap` 是为了保证 `help` 的显示顺序。`Parser` 不再判断合法性，只负责切词并调用 `commands.create(word1, word2)`。

`Game.play()` 的主循环改为：

```java
while (!context.isFinished()) {
    parser.getCommand().execute(context);
}
```

`Game` 删除 `processCommand`、`goRoom`、`quit`、`printHelp`，只保留装配、主循环与欢迎信息。

`execute` 返回 `void` 并接收 `GameContext`，原因如下。若传 `Game`，命令需要调用 `Game` 的私有方法，必须扩大 `Game` 的公开接口，且命令难以脱离 `Game` 测试。若返回 `CommandResult`，结果对象需要承载输出文本、房间变化与结束标志，由 `Game` 再解释这些结果，逻辑会重新回到 `Game`，对当前规模的文本游戏没有必要。`GameContext` 集中保存玩家、输出流、命令词表、结束标志与移动历史，命令只依赖它；`quit` 通过 `context.finish()` 置位，循环以 `isFinished()` 判断是否继续。

注册表存放工厂而非命令实例：命令对象需要保存本次输入的第二词，每次查表创建新对象语义明确，分配代价很小。`Supplier` 不带参数，无法传入第二词。无状态命令加外部传参的复用方式也可行，但一个命令对象将不再对应一次具体输入。

### 2.2 迁移步骤与行为验证

重构分为若干提交，每个提交均保证可编译、可运行：

1. `2b78725`：新增 `GameContext`，将当前房间与输出从 `Game` 移出，主循环与旧 `processCommand` 保持不变，输出一致。
2. `e25498c`：命令对象化，新增四个命令子类，注册表替换白名单，`Parser` 改为查表，`Game` 删除旧的四个方法。
3. `2763e45`：为 `GameContext` 与 `Parser` 的构造参数及 `setCurrentRoom` 增加 `Objects.requireNonNull` 校验。
4. `abcce38`、`19dbbd6`：引入 Maven 与 JUnit 5，新增 6 个测试类、14 个用例。

没有采用“先写空实现、逐个填充”的方式。`Command` 改为抽象类后，旧 `processCommand` 依赖的 `getCommandWord()` 与 `isUnknown()` 已不存在，新旧体系无法共存；若保留抛异常的空实现，中间提交中的游戏无法运行。

重构前在 `2b78725` 上创建标签 `before-command-refactor`，用同一组输入运行旧版与新版，输出文件用 `fc /b` 比较，结果完全一致。之后功能变化产生的输出差异记录在新的 golden 文件中，不属于重构回归。

### 2.3 重构后的类与 UML

| 类 | 职责 |
|----|------|
| `Main` | 创建 `Game` 并传入 `System.out`，调用 `play()` |
| `Game` | 创建房间、注册表、上下文与解析器，运行主循环，放置演示物品 |
| `GameContext` | 保存玩家、输出流、命令词表、结束标志、移动历史，代理当前房间读写，打印房间信息 |
| `Parser` | 读取一行并切出前两个词，调用 `CommandWords.create()` |
| `Command` | 抽象基类，保存第二词，声明 `execute(GameContext)` |
| `GoCommand` | `go` 命令，按方向移动 |
| `HelpCommand` | `help` 命令，打印帮助与命令词表 |
| `QuitCommand` | `quit` 命令，决定是否结束游戏 |
| `UnknownCommand` | 命令词未注册时的提示 |
| `LookCommand` | `look` 命令，打印房间描述与物品 |
| `BackCommand` | `back` 命令，沿历史回退一层 |
| `TakeCommand` | `take` 命令，将房间物品放入背包 |
| `DropCommand` | `drop` 命令，将背包物品放回房间 |
| `ItemsCommand` | `items` 命令，汇总房间与背包物品及重量 |
| `EatCommand` | `eat` 命令，吃掉可食用物品并提升负重上限 |
| `CommandWords` | 命令词到命令工厂的注册表 |
| `Room` | 房间描述、出口表、物品列表与物品行格式化 |
| `Item` | 物品名称、描述、重量、可拾取标记、食用加成 |
| `Player` | 玩家姓名、当前房间、背包与负重上限 |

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
        -Player player
        -PrintStream out
        -CommandWords commands
        -Deque history
        -boolean finished
        +getPlayer() Player
        +getCurrentRoom() Room
        +moveTo(Room)
        +stepBack() boolean
        +print(String)
        +println(String)
        +printCurrentRoom()
        +commandWords() Collection
        +isFinished() boolean
        +finish()
    }
    class Player {
        -String name
        -Room currentRoom
        -List items
        -int maxWeight
        +getItems() List
        +getTotalWeight() int
        +canCarry(Item) boolean
        +take(Item) boolean
        +drop(String) Item
        +findItem(String) Item
        +increaseMaxWeight(int)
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
    class BackCommand
    class TakeCommand
    class DropCommand
    class ItemsCommand
    class EatCommand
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
        +findItem(String) Item
        +removeItem(Item) boolean
        +getLongDescription() String
        +getItemString() String
        +formatItems(List) String
    }
    class Item {
        -String name
        -String description
        -int weight
        -boolean pickable
        -int capacityBonus
    }

    Main ..> Game : 创建并启动
    Game *-- Parser : 持有
    Game *-- GameContext : 持有
    Game ..> CommandWords : 创建并装配
    Game ..> Item : 放置演示物品
    GameContext --> Player : 持有
    Player --> Room : currentRoom
    Player o-- Item : items 0..*
    Parser ..> CommandWords : 查表
    CommandWords ..> Command : 工厂创建
    Command <|-- GoCommand
    Command <|-- HelpCommand
    Command <|-- QuitCommand
    Command <|-- UnknownCommand
    Command <|-- LookCommand
    Command <|-- BackCommand
    Command <|-- TakeCommand
    Command <|-- DropCommand
    Command <|-- ItemsCommand
    Command <|-- EatCommand
    Room --> Room : exits 0..*
    Room o-- Item : items 0..*
```

### 2.4 重构后的 `go east` 过程

`Parser.getCommand()` 读到 `go east` 后切出两个词，调用 `CommandWords.create("go", "east")`。注册表通过 `GoCommand::new` 创建命令对象。`Game.play()` 调用 `command.execute(context)`，动态分派到 `GoCommand.execute`。该方法在当前房间查到 `east` 对应的 `theater`，调用 `context.moveTo(theater)` 记录历史并切换房间，再调用 `context.printCurrentRoom()` 打印新房间信息。`Game` 不再判断命令词。

### 2.5 量化对比

| 项目 | 重构前 | 重构后 |
|------|--------|--------|
| `Game.java` 行数 | 240 | 130 |
| 命令实现位置 | `Game` 中 4 个相关方法 | 10 个命令类 |
| 命令分派 | `processCommand` 的 if-else 链 | 注册表查表后多态调用 |
| 新增一个命令的改动 | 2 个类、至少 3 处 | 新增 1 个命令类，注册表增加 1 行 |
| 测试用例数 | 0 | 49 |

## 三、功能扩充

### 3.1 `look` 与物品模型

`Item` 保存名称、描述、重量、`pickable` 与 `capacityBonus`，字段均为 `final`。名称必须是非空且不含空白字符的单词，以便 `take cookie` 使用第二词表示物品名；重量为正整数。`Room` 增加 `ArrayList<Item> items`，提供 `addItem`、`getItems`（只读视图）、`findItem`、`removeItem`。

`LookCommand` 打印房间长描述，再打印物品行：空房间输出 `There is nothing here.`，有物品时按加入顺序输出 `Items here: cookie (1), book (3)`。物品行由 `Room.getItemString()` 生成，`look` 注册后 `help` 词表增加一项。该功能没有修改 `Game` 的分派代码，只新增命令类与一行注册。

### 3.2 `back`

`GameContext` 增加 `Deque<Room> history`。`moveTo(Room)` 先压入当前房间再切换；`stepBack()` 弹出栈顶并切回，空栈返回 `false`。`setCurrentRoom` 降为包级可见，只负责不记录历史的房间切换，供 `moveTo`、`stepBack` 及将来的传送功能使用。`GoCommand` 改为调用 `moveTo`；`BackCommand` 回退成功后打印上一房间的信息，空栈时输出 `You are at the beginning.`。

### 3.3 `Player`、背包与 `take/drop/items`

`Player` 保存姓名、当前房间、物品列表与负重上限（默认 10）。`GameContext` 将当前房间的读写委托给 `Player`，移动历史仍由上下文维护。`Player` 提供 `canCarry`、`take`、`drop`、`findItem`、`getTotalWeight`；`take` 在超限时返回 `false`，`drop` 返回取出的物品或 `null`。

`TakeCommand` 先查找物品；不存在时输出 `There is no <name> here.`；不可拾取时输出 `You cannot pick that up.`；否则调用 `Player.take(item)`，仅在返回 `true` 时从房间移除并输出 `You take the <name>.`。入包判断只在 `Player.take` 中进行一次，超限时输出 `You cannot carry that much.`，房间物品不变。`DropCommand` 调用 `Player.drop(name)`，成功则放回房间并输出 `You drop the <name>.`，不存在时输出 `You don't have <name>.`。

`ItemsCommand` 输出两行，分别汇总房间与背包物品及总重，背包行附带负重上限：

```text
Items here: cookie (1), book (3); total 4
You carry: pen (1); total 1 / 10
```

`Game.createRooms()` 在 lab 放置 `cookie`（重 1），在 office 放置 `book`（重 10）与 `plant`（重 5，不可拾取）。`book` 取 10 是为了让默认上限 10 在真实游戏中可被触发：先取 `cookie` 再取 `book` 时总重 11，会输出一次超重提示。

### 3.4 教材练习对齐

**进入房间显示物品（练习 7-20）。** `Room.getItemString()` 与 `Room.formatItems(List<Item>)` 统一生成物品行，`GameContext.printCurrentRoom()` 打印房间长描述，并在房间有物品时追加物品行。`GoCommand` 与 `BackCommand` 成功后均调用该方法。进入空房间不追加 `There is nothing here.`，`look` 的输出保持不变。

**不可拾取物品（7.12.2）。** 采用布尔字段 `Item.pickable`，而非将重量设为超过上限。原因是 `eat` 会提升负重上限，以重量模拟的不可拾取会在上限提高后失效。3 参构造器默认可拾取，4 参构造器可指定；`TakeCommand` 对 `pickable` 为 `false` 的物品输出 `You cannot pick that up.` 并保留原处。

**吃魔法饼干提升负重（练习 7-34）。** `Item.capacityBonus` 表示食用后增加的负重上限，`cookie` 为 5；`Player.maxWeight` 改为可变并新增 `increaseMaxWeight(int)`。`EatCommand` 要求物品已在背包中：缺参数输出 `Eat what?`，未携带输出 `You don't have <name>.`，不可食用输出 `You can't eat that.`，成功则移除物品、提升上限并输出 `You eat the <name>. Your carrying capacity is now <上限>.`。`eat` 注册在最后，`help` 词表为 9 项：`go  quit  help  look  back  take  drop  items  eat`。

与前一天相比，`out/golden-day3.txt` 只在 `help` 命令词列表一行发生变化，其余输出一致；进入有物品房间时新增物品行属于练习 7-20 的行为变化，由 `GoCommandTest` 与 `BackCommandTest` 覆盖。

## 四、测试与验证

### 4.1 单元测试

测试位于 `test/cn/edu/whut/sept/zuul`，包名与源码一致，使用 JUnit 5。共 14 个测试类、49 个用例：

| 测试类 | 用例数 | 覆盖内容 |
|--------|--------|----------|
| `GoCommandTest` | 4 | 缺方向、无出口、移动成功、进入有物品房间显示物品 |
| `BackCommandTest` | 4 | 起点边界、单层回退、多层回退、回到有物品房间显示物品 |
| `QuitCommandTest` | 2 | 无参结束、带参只提示 |
| `HelpCommandTest` | 1 | 帮助文本逐字节比较（含两个空格） |
| `UnknownCommandTest` | 1 | 未注册命令提示 |
| `CommandWordsTest` | 4 | 已注册、未注册、null 首词、词表顺序与只读 |
| `GameContextTest` | 5 | 结束标志、切换房间、null 校验、`moveTo` 压栈、空栈回退 |
| `RoomTest` | 4 | 添加与查询、只读视图、插入顺序、null 校验 |
| `LookCommandTest` | 3 | 空房间、有物品、顺序稳定 |
| `TakeCommandTest` | 5 | 缺参数、物品不存在、成功、超重、不可拾取 |
| `DropCommandTest` | 3 | 缺参数、未携带、成功放回 |
| `ItemsCommandTest` | 3 | 空状态、物品总览、自定义负重上限 |
| `PlayerTest` | 6 | 初始状态、负重累加、超限拒绝、`drop`、找不到物品、提升上限 |
| `EatCommandTest` | 4 | 缺参数、未携带、不可食用、吃掉后提升上限 |

断言以输出与状态为主。输出通过 `ByteArrayOutputStream` 捕获并以 UTF-8 转为字符串比较，换行使用 `System.lineSeparator()`；状态使用 `assertSame`、`assertTrue`、`assertFalse`；异常使用 `assertThrows`。`Parser` 没有单元测试：其构造器绑定 `System.in`，提示符直接写入 `System.out`，输入输出尚未注入，属于后续改进点。

### 4.2 构建与持续集成

`pom.xml` 设置 `maven.compiler.release=17`，`<sourceDirectory>` 与 `<testSourceDirectory>` 分别指向 `src` 和 `test`，未迁移原有源码目录。测试依赖为 JUnit Jupiter 5.10.5，编译器插件 3.13.0，surefire 插件 3.2.5；`.gitignore` 增加 `/target/`。

新增 `.github/workflows/build.yml`：向 `master` 推送或提交 Pull Request 时，在 ubuntu-latest 上使用 Temurin 17 执行 `mvn -B test`。仓库原有的 `linter.yml` 配置了 `branches-ignore: [master]`，不会在 master 上运行。

### 4.3 验证结果

`mvn -o test` 的结果为 `Tests run: 49, Failures: 0, Errors: 0, Skipped: 0`，构建成功。`javac -Xlint:all` 与 `javadoc -Xdoclint:all -author -version` 均无警告。

行为验证使用 golden 输出对比：重构前后同一组输入逐字节一致；之后每次功能变化均保存新基线 `out/golden-look.txt`、`out/golden-day2.txt`、`out/golden-day3.txt`，变化均来自命令词表增加及相应功能输出。golden 文件位于 `out/` 目录，该目录已被 `.gitignore` 忽略。

## 五、说明与后续工作

原始 `Game.java` 的类注释位于 `package` 声明之前，`javac -Xlint:all` 会报告文档注释未附加到任何声明；已移至类声明之前。统计源码行数需使用 UTF-8 编码读取，否则中文注释在 Windows 默认编码下会被错误解析。

后续可做的工作包括：为 `Parser` 注入输入输出流以支持单元测试；将命令参数模型扩展为 `List<String>`，以支持多词物品名或参数；利用包级 `setCurrentRoom` 实现不进入历史的传送房间；在此基础上增加图形界面或网络多人模式。
