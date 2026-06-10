package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Note::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "markdown_editor_db"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.noteDao())
                }
            }
        }

        suspend fun populateDatabase(noteDao: NoteDao) {
            val now = System.currentTimeMillis()
            val hourMs = 3600000L
            val dayMs = 86400000L

            // Note 1: Design Draft
            noteDao.insertNote(
                Note(
                    title = "设计草案",
                    content = """# 构建现代化的 Markdown 移动编辑体验

本文探讨了如何利用 Material Design 3 的设计语言为移动端用户创造一个沉浸、高效的文字处理环境。

## 1. 设计原则
在设计 **Markdown编辑器** 时，我们始终坚持“内容优先”的原则。通过减少视觉杂讯，用户可以将注意力完全集中在创作本身。
- **一致性：** 使用统一的色彩令牌与间距系统。
- **响应式：** 适配从移动端到桌面端的不同屏幕尺寸。
- **实时性：** 毫秒级的实时预览渲染，所见即所得。

## 2. 技术架构
我们的渲染引擎基于现代化的渲染逻辑，支持复杂的语法扩展，包括数学公式与图表。
```javascript
function initializeEditor() {
    const config = {
        theme: 'material-3-dark',
        autoSave: true,
        renderEngine: 'ultra-fast-v2'
    };
    
    console.log("编辑器初始化成功，当前主题：" + config.theme);
}
```

> “好的设计不仅是视觉上的美感，更是功能与形式的完美融合。” —— 匿名设计师

## 3. 交互细节
所有的交互都经过精心打磨，例如底部的导航栏采用了 Level 2 的色调海拔，既区分了层级，又避免了沉重的阴影带来的视觉压迫感。""",
                    category = "# 产品设计",
                    isStarred = false,
                    lastModified = now - 2 * hourMs
                )
            )

            // Note 2: Starred - Personal Plan
            noteDao.insertNote(
                Note(
                    title = "2024年个人发展计划",
                    content = """# 2024年个人发展计划

新的年度，新的跨越。这里是我未来一年的个人提升与技能锤炼纲要。

## 🌟 核心目标
1. **深度掌握 Jetpack Compose**：完成 3 个高保真移动端系统设计。
2. **研究 KSP 编译器原理**：阅读 Room/Hilt 底层代码并尝试编写自研宏和注释处理器。
3. **流畅掌握英文对话**：每周与外部优秀开发者进行至少两次英语线上沙龙交流。

## 📖 精读图书
- 《重构：改善既有代码的设计》
- 《Material Design 3 深度设计哲学》
- 《高性能安卓开发：深入并发与性能调优》

> 静下心来，厚积薄发。""",
                    category = "# 个人提升",
                    isStarred = true,
                    lastModified = now - 180 * dayMs // Late 2023
                )
            )

            // Note 3: Starred - React Note
            noteDao.insertNote(
                Note(
                    title = "React 深度指南笔记",
                    content = """# React 深度指南与底层调试

整理来自官方文档与专家委员会的重要实战笔记，涵盖 Fiber 机制与并发。

## 🚀 自定义 Hooks 精髓
- 自定义 Hook 是一种重用状态逻辑的机制，本身并不共享状态，每次调用均具有独立状态。
- 必须严格以 `use` 命名，以便辅助 Linter 规则静态分析。

```javascript
function useWindowWidth() {
    const [width, setWidth] = useState(window.innerWidth);
    useEffect(() => {
        const handleResize = () => setWidth(window.innerWidth);
        window.addEventListener('resize', handleResize);
        return () => window.removeEventListener('resize', handleResize);
    }, []);
    return width;
}
```

### Concurrent Mode 并发渲染
React 18 开创的全新概念。在并发渲染中，更新可以被中断、恢复，或者完全放弃，极大地优化了移动设备的 CPU 资源负载。""",
                    category = "# 前端框架",
                    isStarred = true,
                    lastModified = now - 160 * dayMs
                )
            )

            // Note 4: Starred - Book recommendations
            noteDao.insertNote(
                Note(
                    title = "年度书单推荐 (Markdown版)",
                    content = """# 2024 推荐书单 (Markdown版)

推荐以下能触达心灵与激发技术灵感的读物：

*   **《黑客与画家》**：保罗·格雷厄姆的互联网思维。
*   **《设计心理学》**：探索产品形式与交互细节的深度融合。
*   **《沟通的艺术》**：提升跨团队沟通的软实力。

> 写作是一场孤独的旅行。""",
                    category = "# 读书推荐",
                    isStarred = true,
                    lastModified = now - 1 * dayMs
                )
            )

            // Note 5: Starred - Tailwind CSS configuration
            noteDao.insertNote(
                Note(
                    title = "TailwindCSS 配置模板",
                    content = """# TailwindCSS 配置模板精选

由于 Tailwind 采用的是基于类名的原子样式设计，优秀的配置文件可轻松实现多套主题在深色与浅色模式之间切换。

```javascript
module.exports = {
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        primary: '#cfbcff',
        background: '#141317',
        surface: '#201f23',
        onBackground: '#e5e1e7'
      }
    }
  }
}
```""",
                    category = "# 样式模版",
                    isStarred = true,
                    lastModified = now - 3 * hourMs
                )
            )

            // Note 6: Work log
            noteDao.insertNote(
                Note(
                    title = "工作日志",
                    content = """# 研发日报 & 开发问题追踪

## 今日工作
1. 编写 Markdown 极简编译核心，确保渲染速度保持在毫秒级以内。
2. 重构了 Settings 偏好设置模块，添加莫奈动态取色开关与极简 CSS 深色样式微调。

## 待办内容
- [ ] 优化移动端触控反馈，确保点击 Material Ripple 效果更爽气灵动。
- [ ] 支持 HTML/MD 双通道离线高保真文件导出。
- [ ] 修复草稿自动保存功能在未完结输入时产生的轻微抖动。""",
                    category = "# 研发记录",
                    isStarred = false,
                    lastModified = now - 1 * dayMs - 4 * hourMs
                )
            )

            // Note 7: Q3 Plan
            noteDao.insertNote(
                Note(
                    title = "2024年Q3计划",
                    content = """# 2024年第3季度工作计划与交付重点

第3季度的核心侧重点在于性能深度榨干以及体验细节的像素级打磨。

## 目标一：10x 渲染加速
- 将旧的树形解析替换为高效率的双指针滑动窗口扫描解器。
- 减少渲染主画布期间的 GC 申请垃圾回收开销。

## 目标二：Material 3 自适应布局
- 支持折叠屏与 Expanded 平板展开双分栏模式（List-Detail 模式）。
- 在宽屏设备下隐藏底部导航条，切换为左侧响应式 Navigation Rail 支持。""",
                    category = "# 战略规划",
                    isStarred = false,
                    lastModified = now - 3 * dayMs
                )
            )

            // Note 8: Migrating guide
            noteDao.insertNote(
                Note(
                    title = "重要：账号迁移指南",
                    content = """# 重要：账号迁移指南 (Q1/24)

为了保障您的数据安全与访问速度，系统正针对历史账户进行大规模灰度迁移。

## 迁移步骤
1. 打开应用进入「设置」选项卡。
2. 绑定您最新的安全验证邮箱。
3. 激活设备离线本端加密。

> 提示：离线数据在迁移完成后会有 30 天的原型备份期，可以随时从垃圾桶恢复。""",
                    category = "# 产品设计",
                    isStarred = false,
                    lastModified = now - 80 * dayMs
                )
            )

            // Note 9: Front end framework architecture
            noteDao.insertNote(
                Note(
                    title = "会议记录-前端架构",
                    content = """# 技术会议纪要 - 团队前端底层演进

## 讨论议题
1. 抛弃传统的 Fragment 管理方式，转为全功能 Jetpack Compose 架构。
2. 以 Room db + Flow 搭建的 MVI 单向数据流动框架一期建设总结。

## 会议决议
- 新的 Markdown 渲染核心将作为轻量级子模块剥离。
- 日志本地库增加加密密钥，防止在沙盒外部被漏洞劫持。""",
                    category = "# 技术会议",
                    isStarred = false,
                    lastModified = now - 90 * dayMs
                )
            )

            // TRASH BIN SEEDING:
            // Trash Note 1
            noteDao.insertNote(
                Note(
                    title = "2023年度工作总结草稿.md",
                    content = """"回顾过去一年的KPI完成情况，主要的挑战在于跨部门沟通，导致多个版本延期交付，但核心主流程一期已经全部上线跑通..." """,
                    isStarred = false,
                    isTrashed = true,
                    trashedTime = now - 2 * dayMs,
                    lastModified = now - 150 * dayMs
                )
            )

            // Trash Note 2
            noteDao.insertNote(
                Note(
                    title = "JavaScript学习笔记_旧版.md",
                    content = """"## 原型链与继承\n每一个对象都有一个指向它的原型(prototype)对象的内部链接，该原型对象又有自己的原型，直到 null..." """,
                    isStarred = false,
                    isTrashed = true,
                    trashedTime = now - 5 * dayMs,
                    lastModified = now - 200 * dayMs
                )
            )

            // Trash Note 3 (Image/Media file)
            noteDao.insertNote(
                Note(
                    title = "灵感参考图_废弃.jpg",
                    content = "灵感视觉图",
                    isStarred = false,
                    isTrashed = true,
                    trashedTime = now - 7 * dayMs,
                    lastModified = now - 80 * dayMs,
                    isImage = true,
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuB1NhdPc41MsA8yt_T6CmUswvdIF_A80DAYSLQGEzSoK7fyKS0aKJA1k7M2xmFb6ztMx4P9-tryRSt_92cUkYNIk0hsPwREh4k9NFpM18SMCyxXbA2zV2T9gy-8KGm5CNmepJYJ2tRcVWkY8liB3xLK06qc7fYD8UCZ66tVCeS8X5UNNJHM12-CVuerQnjzqi4980Voav1T6hpplVod9ZYJgt0MPTQ4z5SG8yoJE2u6bjYGzHQobbQLKE949alZa795rPQ31tJSIspT"
                )
            )
        }
    }
}
