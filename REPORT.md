# 任务一报告：World of Zuul 代码结构与设计缺陷分析

> 工程：`world-of-zuul-1-template`（`cn.edu.whut.sept.zuul`，6 个类；原始模板 341 行，完成 Javadoc 标注后约 670 行，含注释与空行）
> 另有 `package-info.java` 提供包级文档，不含类定义。
> 内容：类清单与职责、类间协作、`go east` 全链路追踪、Parser/CommandWords 的拆分理由、新增命令的改动成本
> 结论：当前实现能跑，但命令分派是 if-else 硬编码，新增命令要改 Game 本身，违反开闭原则；这是任务书点名的设计缺陷。

阅读顺序按调用链走：`Main → Game → Parser → Command → CommandWords → Room`。运行时构造顺序与之不同：`new Game()` 先建 5 个 `Room`（`createRooms()`），再 `new Parser()`，而 `Parser` 构造时才 `new CommandWords()`。

---

## 一、类清单与职责

| # | 类 | 职责（一句话） | 关键成员 / 方法 | 依赖 |
|---|----|----------------|-----------------|------|
| 1 | `Main` | 程序入口，只做两件事：`new Game()`、`game.play()` | `main(String[])` | `Game` |
| 2 | `Game` | 游戏总控：建房间迷宫、跑主循环、把命令分派给具体处理逻辑，并持有"当前房间" | `currentRoom`、`parser`；`play()`、`processCommand()`、`goRoom()`、`quit()`、`printHelp()`、`createRooms()` | `Parser`、`Command`、`Room` |
| 3 | `Parser` | 输入解析：从 `System.in` 读一整行，切成前两个词，委托 `CommandWords` 校验首词，产出 `Command` 对象 | `reader`、`commands`；`getCommand()`、`showCommands()` | `CommandWords`、`Command` |
| 4 | `Command` | 命令的值对象，只装"命令词 + 第二词"两个字符串，并提供 `isUnknown()` / `hasSecondWord()` 判断 | `commandWord`、`secondWord`；两个 getter | 无 |
| 5 | `CommandWords` | 合法命令词的白名单，负责"这个词是不是命令"以及把词表打印给 `help` 用 | `validCommands`（`static final String[]`）；`isCommand()`、`showAll()` | 无 |
| 6 | `Room` | 房间：一段描述 + 一张出口表（方向 → 相邻房间），负责描述文本与出口查询 | `description`、`exits`；`setExit()`、`getExit()`、`getLongDescription()` | `Room`（自关联） |

一句话概括这张表：`Main` 只负责启动，`Game` 是"大脑 + 工厂 + 状态"的混合体，`Parser`/`Command`/`CommandWords` 负责把一行文本变成可判断的命令，`Room` 是纯数据 + 图结构。

### 类间关系（UML）

```mermaid
classDiagram
    class Main
    class Game {
        -Room currentRoom
        -Parser parser
        +play()
        -processCommand(Command) boolean
        -goRoom(Command)
        -quit(Command) boolean
        -printHelp()
        -createRooms()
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
        -HashMap~String,Room~ exits
        +setExit(String, Room)
        +getExit(String) Room
        +getLongDescription() String
    }

    Main ..> Game : 创建并启动
    Game *-- Parser : 持有
    Game --> Room : currentRoom（关联，仅持有引用）
    Game ..> Command : 消费
    Parser *-- CommandWords : 持有
    Parser ..> Command : 创建
    Room --> Room : exits 0..*
```

读图要点：

- `Game` 与 `Parser` 是**组合**（`new` 在构造函数里，生命周期一致）；`Game` 与 `currentRoom` 是**关联**：`Game` 只在 `createRooms()` 里创建房间并 `setExit` 连边，之后仅持有 `currentRoom` 一个引用；房间的归属是 `exits` 图本身（房间之间互相引用），换房间只是换引用，`Game` 销毁也不会连带销毁房间，因此不构成"整体—部分"的组合关系。
- `Command` 是**一次性值对象**：每轮循环 `new` 一个，用完即弃，不持有任何房间/玩家状态。
- `Room --> Room` 是图的边：`exits` 的键是方向字符串，值是另一个 `Room` 的引用，构成有向图（样例中出入口互逆）。
- 依赖方向基本是单向的：`Game → Parser → CommandWords`，`Game → Room`；没有类反过来依赖 `Game`，这是一个好底子（后面改命令体系时可以保留）。

---

## 二、问题 1：一条 `go east` 从键盘到换房间，经过了哪几个对象？

参与对象：`System.in` / `Scanner`（两个：常驻的 `reader` 和临时的 `tokenizer`）、`Parser`、`CommandWords`、`Command`、`Game`、`Room`（两个实例：`outside`、`theater`）。**6 个自定义类全部参与。**

| 步 | 调用点（文件:行） | 发生了什么 |
|----|------------------|-----------|
| 0 | 终端 | 玩家键入 `go east` + 回车，字符进入标准输入流 |
| 1 | `Main.main`（Main.java:5） | `new Game()`（:6）→ 构造函数（Game.java:24） |
| 2 | `Game.createRooms()`（Game.java:33） | 建 5 个 `Room`（:38-42），`setExit` 连边（:45-56），`currentRoom = outside`（:58） |
| 3 | `Game` 构造函数（Game.java:27） | `new Parser()` → `Parser` 构造（Parser.java:10）→ `new CommandWords()`、`new Scanner(System.in)` |
| 4 | `Main.main`（Main.java:7） | 调 `game.play()` → 打印欢迎语（Game.java:66），进入 `while`（:72） |
| 5 | `Parser.getCommand()`（Game.java:73 → Parser.java:16） | 打印 `> `（:22），`reader.nextLine()` 取回整行 `"go east"`（:24） |
| 6 | `Parser.getCommand()` 内部 | 新建临时 `Scanner tokenizer` 只切这一行（:26）；`word1="go"`（:28），`word2="east"`（:30），临时对象用完即丢 |
| 7 | `Parser.getCommand()`（:34）→ `CommandWords.isCommand()`（CommandWords.java:14） | 遍历 `validCommands`（:5），命中 `"go"`，返回 `true` |
| 8 | `Parser.getCommand()`（:35） | `new Command("go", "east")` 返回给 `Game`。此刻 `Command` 不知道 `go` 是什么意思，只装了两个字符串 |
| 9 | `Game.play()`（Game.java:74）→ `processCommand()`（:97） | 拿到命令，进入分派 |
| 10 | `Game.processCommand()` | `command.isUnknown()`（:101 → Command.java:24）判断首词是否为 `null`，此处为 `false` |
| 11 | `Game.processCommand()` | `getCommandWord()` 得 `"go"`（:106），`equals("go")` 命中（:110）→ `goRoom(command)`（:111） |
| 12 | `Game.goRoom()`（:139） | `hasSecondWord()`（:141 → Command.java:29）为 `true`；`getSecondWord()`（:147）得 `"east"` |
| 13 | `Room.getExit("east")`（Game.java:150 → Room.java:42） | 在 `exits` 的 `HashMap` 里按方向查表，返回 `theater` 的引用 |
| 14 | `Game.goRoom()`（:152-157） | 非 `null` → `currentRoom = nextRoom`（:156）完成"换房间"；`getLongDescription()`（:157 → Room.java:27）拼出 `You are in a lecture theater.` 和 `Exits: west` 并打印 |
| 15 | `Game.play()`（:72） | `finished` 仍为 `false`，回到循环开头，等待下一条命令 |

### 口头版（30 秒，不看代码）

> `Scanner` 从标准输入读到一行 `go east`；`Parser` 用第二个 `Scanner` 把它切成两个词，交给 `CommandWords` 查白名单，确认 `go` 是合法动词后，`new` 一个只装 `("go","east")` 的 `Command`；这个 `Command` 回到 `Game.play()` 的循环，进入 `processCommand`，按首词匹配到 `go` 分支，转给 `goRoom`；`goRoom` 用第二词 `east` 去当前 `Room` 的出口 `HashMap` 里查相邻房间，查到就把 `currentRoom` 指向它并打印新房间描述；没查到就打印 `There is no door!`。

**关键点：`Command` 全程只是数据，不做任何判断；真正的"这词能不能用"在 `CommandWords`，真正的"这词干什么"在 `Game.processCommand`——知识被拆到了两个地方。**

---

## 三、问题 2：Parser 和 CommandWords 为什么要分成两个类？合并成一个会怎样？

### 分开的理由

1. **职责不同**：`Parser` 管**输入与语法**——从哪读、怎么切、怎么构造 `Command`；`CommandWords` 管**领域词汇**——游戏认识哪些动词。一个是基础设施，一个是游戏规则。
2. **变化原因不同（单一职责）**：换输入方式（GUI、网络、回放脚本、单元测试注入）只改 `Parser`；增删命令只改 `CommandWords`。合成一个类，两类互不相干的改动挤在同一处，回归风险变大。
3. **可测试性**：`CommandWords.isCommand()` 是纯函数，不依赖 `System.in`，可以直接 `new` 出来断言。`Parser` 一构造就绑定标准输入，单测必须重定向 `System.in`；若把词表并进去，连"验词"这个最简单的测试也被拖进 IO 环境。
4. **可复用**：词表不止解析要用——`help` 打印命令列表用的就是同一份（`Game.printHelp()` → `parser.showCommands()` → `CommandWords.showAll()`）。将来 GUI 生成按钮、命令工厂注册，也都要这份"合法动词"清单。把它留在 `CommandWords` 里，一份数据多处使用。
5. **`Parser` 已经在做太多事**：它同时负责"读一行"（`Scanner`）、"切词"（临时 `Scanner`）、"合法性判断"（委托）和"造对象"（`new Command`）。再把词表塞进来，`Parser` 会变成输入层的小型上帝类。

### 合并成一个会怎样

- 词表变成 `Parser` 的私有静态数组，**帮助信息要么继续硬编码在 `Game.printHelp()`，要么 `Parser` 再开一个"打印命令"的方法**——`Parser` 同时是读取器、切词器、词典、帮助文案生成器。
- 任何"加一个命令词"的改动都会触碰负责输入基础设施的类，改动面与风险面不对等。
- 想在不碰 `System.in` 的情况下测试词表，做不到；想换输入源，得连词表一起搬。
- 更隐蔽的代价：**`Parser` 会被迫知道"命令有哪些"，而 `Game` 也知道"命令有哪些"**（if-else 链），两份知识仍然分裂，只是从"两个类"变成"两个方法"。

### 但这次拆分并不彻底（为问题 3 埋线）

- `CommandWords` 被 `Parser` **私有持有**，`Game` 只能通过 `parser.showCommands()` 间接触达，是"迪米特法则"上的一个瑕疵；更好的做法是把 `CommandWords` 提到 `Game` 层，同时交给 `Parser` 使用。
- 真正的"合法命令集合"其实是两处的**交集**：`CommandWords` 认词 + `Game.processCommand` 认行为。少改一处就出错（见下节实测）。
- `validCommands` 是 `static` 数组，`CommandWords` 构造函数是空的——它虽然是配置型对象，却无法注入不同词表。

---

## 四、问题 3：加一个新命令（如 `look`），按现在的写法要改几个地方？

### 最小可用实现：2 个类、3 处修改

| # | 位置 | 改什么 | 不改的后果 |
|---|------|--------|-----------|
| 1 | `CommandWords.java:5` | 数组里加 `"look"` | 首词校验失败，`Parser` 返回 `new Command(null, word2)`，`Game` 打印 `I don't know what you mean...` |
| 2 | `Game.java:110` 之后 | 加一个 `else if (commandWord.equals("look"))` 分支 | 命令被认作合法但无分支命中，`wantToQuit` 保持 `false`，**静默无任何反应**（实测见下） |
| 3 | `Game` 类中 | 新增 `private void look(Command command)` 方法实现具体逻辑 | 没地方写逻辑；且每加一个命令，`Game` 就多一个方法，继续膨胀 |

顺带不用改的地方：`help` 的命令列表不用动，因为 `showAll()` 遍历的就是同一份 `validCommands`——这是词汇表集中在 `CommandWords` 带来的唯一直接好处。

### 实测证据：只改白名单会发生什么

为了验证第 2 条的后果，我在临时副本里**只**往 `validCommands` 加了 `"look"`，不改 `Game`，编译运行：

```text
> look
> Thank you for playing.  Good bye.
```

两次提示符之间没有任何输出——命令合法、却没被处理，用户以为程序卡住。这比"不认识"更糟：**错误被静默吞掉**。

### 若 `look` 要真正"看到房间里的物品"，还要改更多

- `Room` 增加物品列表字段与访问器（`Room.java`：`description` + `exits` 之外再挂 `items`）；
- `Game.createRooms()` 里给房间填充物品（`Game.java:33-59`）；
- 若引入玩家背包，还要新建 `Player` 类，`Game` 把 `currentRoom` 挪过去，`goRoom()`/`processCommand()` 的签名随之改变；
- **命令参数超过两个词就装不下**：`Command` 只有 `commandWord` + `secondWord` 两个字段（Command.java:5-6），`Parser` 也只切前两个词、第三个词之后的输入直接丢弃（Parser.java:27-31）。像 `take magic cookie`、`look at the cookie` 这类命令，必须同时改 `Command` 与 `Parser`，并重新审视所有 handler 的取参方式。

### 这就是任务书点名的设计缺陷

1. **违反开闭原则（OCP）**：新增一种命令 = 修改已有类 `Game` 的 `processCommand()`，还要重新编译整个 `Game`。命令无法作为独立单元添加。
2. **双源真相 / 隐式契约**：`CommandWords` 管"哪些词合法"，`Game.processCommand` 管"每个词干什么"，二者靠人工同步；忘记任一处都会产生"不认识"或"静默无反应"。
3. **`Game` 是上帝类**：建迷宫、主循环、命令分派、三条命令的具体实现、当前房间状态，全压在一个类里，`processCommand()` 的 if-else 链随命令数线性增长。
4. **没有扩展点与上下文对象**：`Command` 是纯字符串容器，没有 `execute()`；命令拿不到统一的"游戏上下文"（玩家、当前房间、输出），因此既无法独立测试，也无法按命令拆类。
5. **`Command`/`Parser` 硬编码"两个词"**：命令语法被写死，任何带多词参数或不带参数的扩展都受限。

### 改进方向（后续实现，本报告不落地）

- 把 `Command` 升级为抽象类/接口（如 `execute()`），派生 `GoCommand`、`HelpCommand`、`QuitCommand`、`LookCommand`——**一个命令一个类**，新命令只新增文件。
- 把 `CommandWords` 从 `String[]` 换成 `Map<String, Command>`（或 `Map<String, Supplier<Command>>` 工厂/注册表），`Parser` 只负责"切词 → 查表 → 返回命令实例"，不再判断合法性。
- 引入 `Player` 承载"当前房间 + 背包"，`Game` 退化为"装配 + 主循环 + 异常兜底"。
- 这样加 `look` 的代价变成：新增 `LookCommand.java` + 注册 1 行，`Game.processCommand()` 一行不动。

---

## 五、实测记录

环境：`javac 27.0.1.0.2`（Windows），`-encoding UTF-8`，输出目录 `out/classes`（已被 `.gitignore` 忽略）。

```text
$ javac -encoding UTF-8 -d out\classes src\...\*.java        # 6 个类编译通过
$ printf "go east\nlook\nquit\n" | java -cp out\classes cn.edu.whut.sept.zuul.Main
Welcome to the World of Zuul!
...
You are outside the main entrance of the university.
Exits: east south west
> You are in a lecture theater.
Exits: west
> I don't know what you mean...
> Thank you for playing.  Good bye.
```

- `go east` 从 `outside` 进入 `theater`，输出新房间描述与出口 `west`，与第二节的链路分析一致；
- `look` 未注册，被 `Parser` 判为 unknown，走 `isUnknown()` 分支；
- 只给 `validCommands` 加 `"look"`、不加 `Game` 分支时，`look` 被静默忽略（见第四节）。

### 标注规范上的一个发现

模板中 `Game` 的类注释位于 `package` 声明之前。按 Javadoc 规范，文档注释必须紧贴它所描述的声明，因此这段注释实际不会绑定到 `Game` 类上——`javac -Xlint:all` 会给出 `Game.java:1: warning: [dangling-doc-comments] 文档注释未附加到任何声明`。标注时已将其移至类声明之前，修正后该警告消失。这说明样例代码在注释规范上本身并不完全合规。

另注：本工程源码含大量中文注释，在中文 Windows 上统计行数须显式按 UTF-8 读取（如 `(Get-Content $f -Encoding UTF8).Count`），默认按 GBK 解码会系统性少算。

---

## 六、下一步

按任务书顺序，本报告对应"阅读和描述样例工程"；接下来：

1. 6 个类与包级的 Javadoc 标注已完成（见本次提交），后续把 UML 图纳入最终报告；
2. 实施第四节的改进：`Command` 抽象化 + 工厂/注册表 + `Player`，优先落地 `look`（配合房间物品）与 `back`；
3. 为 `Command`、`CommandWords`、`Room`、`Parser` 补单元测试，确保改造前后 `go`/`help`/`quit` 行为不回归。
