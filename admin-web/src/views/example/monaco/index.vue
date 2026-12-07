<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 头部：标题 + 搜索 + 操作 -->
      <div class="section-header">
        <div class="header-main">
          <div class="title-area">
            <el-icon :size="22" class="title-icon"><Edit /></el-icon>
            <div class="title-text">
              <span class="main-title">代码编辑器（Monaco Editor）</span>
              <span class="sub-title">支持多种语言、代码高亮、智能提示</span>
            </div>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="header-actions">
          <el-select v-model="language" @change="changeLanguage" class="action-select">
            <el-option v-for="lang in languages" :key="lang.value" :label="lang.label" :value="lang.value" />
          </el-select>
          <el-select v-model="theme" @change="changeTheme" class="action-select">
            <el-option label="VS Code Dark" value="vs-dark" />
            <el-option label="VS Code Light" value="vs" />
            <el-option label="High Contrast" value="hc-black" />
          </el-select>
          <el-button @click="formatCode">
            <el-icon><MagicStick /></el-icon>格式化
          </el-button>
          <el-button type="primary" @click="runCode">
            <el-icon><VideoPlay /></el-icon>运行
          </el-button>
        </div>
      </div>

      <div class="editor-wrapper">
        <el-row :gutter="20" class="full-height">
          <!-- 左侧：代码编辑器 -->
          <el-col :span="16" class="full-height">
            <el-card class="editor-card full-height">
              <template #header>
                <div class="card-header">
                  <span>编辑器</span>
                  <div class="header-actions">
                    <el-button size="small" @click="loadExample">
                      <el-icon><Document /></el-icon>加载示例
                    </el-button>
                    <el-button size="small" @click="copyCode">
                      <el-icon><DocumentCopy /></el-icon>复制
                    </el-button>
                    <el-button size="small" type="danger" @click="clearCode">
                      <el-icon><Delete /></el-icon>清空
                    </el-button>
                  </div>
                </div>
              </template>
              <div ref="editorContainer" class="editor-container"></div>
            </el-card>
          </el-col>

          <!-- 右侧：控制台和输出 -->
          <el-col :span="8" class="full-height">
            <el-card class="output-card full-height">
              <template #header>
                <div class="card-header">
                  <span>输出</span>
                  <el-button size="small" @click="clearOutput">
                    <el-icon><Delete /></el-icon>清空
                  </el-button>
                </div>
              </template>
              <div class="output-container">
                <div v-for="(log, index) in logs" :key="index" class="log-item" :class="log.type">
                  <span class="log-time">{{ log.time }}</span>
                  <span class="log-content">{{ log.content }}</span>
                </div>
                <div v-if="logs.length === 0" class="empty-output">
                  <el-icon><InfoFilled /></el-icon>
                  <p>点击"运行"按钮查看输出结果</p>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit, MagicStick, VideoPlay, Document, DocumentCopy, Delete, InfoFilled } from '@element-plus/icons-vue'
import * as monaco from 'monaco-editor'

const editorContainer = ref<HTMLElement>()
let editor: monaco.editor.IStandaloneCodeEditor | null = null

const language = ref('javascript')
const theme = ref('vs-dark')
const logs = ref<{ type: string; time: string; content: string }[]>([])

const languages = [
  { label: 'JavaScript', value: 'javascript' },
  { label: 'TypeScript', value: 'typescript' },
  { label: 'HTML', value: 'html' },
  { label: 'CSS', value: 'css' },
  { label: 'JSON', value: 'json' },
  { label: 'Python', value: 'python' },
  { label: 'Java', value: 'java' },
  { label: 'SQL', value: 'sql' },
  { label: 'XML', value: 'xml' },
  { label: 'YAML', value: 'yaml' }
]

const examples: Record<string, string> = {
  javascript: `// JavaScript 示例代码
function fibonacci(n) {
  if (n <= 1) return n;
  return fibonacci(n - 1) + fibonacci(n - 2);
}

console.log("斐波那契数列前10项:");
for (let i = 0; i < 10; i++) {
  console.log(\`F(\${i}) = \${fibonacci(i)}\`);
}

// 数组操作示例
const numbers = [1, 2, 3, 4, 5];
const doubled = numbers.map(n => n * 2);
console.log("原始数组:", numbers);
console.log("翻倍后:", doubled);

// 异步操作示例
async function fetchData() {
  console.log("模拟异步操作...");
  await new Promise(resolve => setTimeout(resolve, 1000));
  console.log("异步操作完成!");
}

fetchData();`,

  typescript: `// TypeScript 示例代码
interface User {
  id: number;
  name: string;
  email: string;
}

class UserManager {
  private users: User[] = [];

  addUser(user: User): void {
    this.users.push(user);
    console.log(\`用户 \${user.name} 已添加\`);
  }

  getUser(id: number): User | undefined {
    return this.users.find(u => u.id === id);
  }

  listUsers(): void {
    console.log("用户列表:");
    this.users.forEach(user => {
      console.log(\`  - \${user.name} (\${user.email})\`);
    });
  }
}

const manager = new UserManager();
manager.addUser({ id: 1, name: "张三", email: "zhangsan@example.com" });
manager.addUser({ id: 2, name: "李四", email: "lisi@example.com" });
manager.listUsers();`,

  html: `<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>示例页面</title>
  <style>
    body {
      font-family: Arial, sans-serif;
      max-width: 800px;
      margin: 0 auto;
      padding: 20px;
    }
    .card {
      border: 1px solid #ddd;
      border-radius: 8px;
      padding: 20px;
      margin: 10px 0;
    }
  </style>
</head>
<body>
  <h1>Hello World</h1>
  <div class="card">
    <h2>卡片标题</h2>
    <p>这是一个示例HTML页面。</p>
    <button onclick="alert('点击了按钮!')">点击我</button>
  </div>
</body>
</html>`,

  css: `/* CSS 示例代码 */
.container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.card {
  background: white;
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  max-width: 400px;
  width: 100%;
  transition: transform 0.3s ease;
}

.card:hover {
  transform: translateY(-5px);
}

.btn {
  background: #667eea;
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 16px;
  transition: background 0.3s ease;
}

.btn:hover {
  background: #5568d3;
}`,

  json: `{
  "name": "示例项目",
  "version": "1.0.0",
  "description": "这是一个示例JSON配置文件",
  "author": "张三",
  "dependencies": {
    "vue": "^3.0.0",
    "element-plus": "^2.0.0"
  },
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview"
  },
  "features": [
    "响应式设计",
    "组件化开发",
    "TypeScript支持"
  ],
  "config": {
    "port": 3000,
    "https": false,
    "open": true
  }
}`,

  python: `# Python 示例代码
def factorial(n):
    """计算阶乘"""
    if n <= 1:
        return 1
    return n * factorial(n - 1)

# 列表推导式
numbers = [1, 2, 3, 4, 5]
squares = [x**2 for x in numbers]
print(f"数字: {numbers}")
print(f"平方: {squares}")

# 类和对象
class Person:
    def __init__(self, name, age):
        self.name = name
        self.age = age
    
    def greet(self):
        print(f"你好，我是{self.name}，今年{self.age}岁")

person = Person("张三", 25)
person.greet()

# 文件操作示例
try:
    print("模拟文件操作...")
    print("文件操作成功!")
except Exception as e:
    print(f"错误: {e}")`,

  java: `// Java 示例代码
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, Java!");
        
        // 创建用户列表
        List<User> users = new ArrayList<>();
        users.add(new User(1, "张三", "zhangsan@example.com"));
        users.add(new User(2, "李四", "lisi@example.com"));
        
        // 遍历用户
        for (User user : users) {
            System.out.println(user);
        }
        
        // 计算阶乘
        System.out.println("5的阶乘: " + factorial(5));
    }
    
    static int factorial(int n) {
        if (n <= 1) return 1;
        return n * factorial(n - 1);
    }
}

class User {
    private int id;
    private String name;
    private String email;
    
    public User(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }
    
    @Override
    public String toString() {
        return String.format("User{id=%d, name='%s', email='%s'}", id, name, email);
    }
}`,

  sql: `-- SQL 示例代码
-- 创建用户表
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 插入示例数据
INSERT INTO users (username, email) VALUES
('张三', 'zhangsan@example.com'),
('李四', 'lisi@example.com'),
('王五', 'wangwu@example.com');

-- 查询所有用户
SELECT * FROM users;

-- 条件查询
SELECT username, email 
FROM users 
WHERE created_at >= '2024-01-01'
ORDER BY created_at DESC;

-- 更新数据
UPDATE users 
SET email = 'zhangsan_new@example.com' 
WHERE username = '张三';

-- 删除数据
DELETE FROM users WHERE username = '王五';`,

  xml: `<?xml version="1.0" encoding="UTF-8"?>
<configuration>
  <appSettings>
    <add key="ApplicationName" value="示例应用" />
    <add key="Version" value="1.0.0" />
    <add key="DebugMode" value="true" />
  </appSettings>
  
  <connectionStrings>
    <add name="DefaultConnection" 
         connectionString="Server=localhost;Database=mydb;User Id=sa;Password=123456;" 
         providerName="System.Data.SqlClient" />
  </connectionStrings>
  
  <system.web>
    <compilation debug="true" targetFramework="4.8" />
    <httpRuntime targetFramework="4.8" />
    <customErrors mode="Off" />
  </system.web>
  
  <log4net>
    <appender name="FileAppender" type="log4net.Appender.RollingFileAppender">
      <file value="logs/app.log" />
      <appendToFile value="true" />
      <layout type="log4net.Layout.PatternLayout">
        <conversionPattern value="%date [%thread] %-5level %logger - %message%newline" />
      </layout>
    </appender>
    <root>
      <level value="DEBUG" />
      <appender-ref ref="FileAppender" />
    </root>
  </log4net>
</configuration>`,

  yaml: `# YAML 示例配置文件
application:
  name: 示例应用
  version: 1.0.0
  description: |
    这是一个多行描述文本
    支持换行和特殊字符

server:
  port: 8080
  host: 0.0.0.0
  ssl:
    enabled: true
    cert: /path/to/cert.pem
    key: /path/to/key.pem

database:
  primary:
    driver: mysql
    host: localhost
    port: 3306
    username: root
    password: "{{DB_PASSWORD}}"
    database: myapp
    pool:
      min: 5
      max: 20
      timeout: 30s

logging:
  level:
    root: INFO
    com.example: DEBUG
  file: logs/application.log
  maxSize: 100MB
  maxHistory: 30

features:
  - name: 用户认证
    enabled: true
  - name: 数据缓存
    enabled: true
    ttl: 3600
  - name: 消息队列
    enabled: false`
}

// 初始化编辑器
onMounted(() => {
  if (editorContainer.value) {
    editor = monaco.editor.create(editorContainer.value, {
      value: examples.javascript,
      language: language.value,
      theme: theme.value,
      fontSize: 14,
      minimap: { enabled: true },
      automaticLayout: true,
      scrollBeyondLastLine: false,
      wordWrap: 'on',
      lineNumbers: 'on',
      roundedSelection: false,
      scrollbar: {
        useShadows: false,
        verticalHasArrows: true,
        horizontalHasArrows: true,
        vertical: 'visible',
        horizontal: 'visible'
      }
    })
  }
})

// 销毁编辑器
onBeforeUnmount(() => {
  if (editor) {
    editor.dispose()
    editor = null
  }
})

// 切换语言
const changeLanguage = () => {
  if (editor) {
    monaco.editor.setModelLanguage(editor.getModel()!, language.value)
  }
}

// 切换主题
const changeTheme = () => {
  monaco.editor.setTheme(theme.value)
}

// 格式化代码
const formatCode = () => {
  if (editor) {
    editor.getAction('editor.action.formatDocument')?.run()
    ElMessage.success('代码已格式化')
  }
}

// 加载示例
const loadExample = () => {
  if (editor && examples[language.value]) {
    editor.setValue(examples[language.value])
    ElMessage.success('示例代码已加载')
  }
}

// 复制代码
const copyCode = () => {
  if (editor) {
    const code = editor.getValue()
    navigator.clipboard.writeText(code).then(() => {
      ElMessage.success('代码已复制到剪贴板')
    })
  }
}

// 清空代码
const clearCode = () => {
  if (editor) {
    editor.setValue('')
    ElMessage.success('代码已清空')
  }
}

// 清空输出
const clearOutput = () => {
  logs.value = []
}

// 运行代码（仅支持 JavaScript）
const runCode = () => {
  if (!editor) return

  const code = editor.getValue()
  logs.value = []

  if (language.value === 'javascript') {
    try {
      // 重写 console.log 以捕获输出
      const originalLog = console.log
      console.log = (...args) => {
        const content = args.map(arg => 
          typeof arg === 'object' ? JSON.stringify(arg, null, 2) : String(arg)
        ).join(' ')
        logs.value.push({
          type: 'log',
          time: new Date().toLocaleTimeString(),
          content
        })
        originalLog.apply(console, args)
      }

      // 执行代码
      // eslint-disable-next-line no-eval
      eval(code)

      // 恢复原始 console.log
      console.log = originalLog

      ElMessage.success('代码执行成功')
    } catch (error: any) {
      logs.value.push({
        type: 'error',
        time: new Date().toLocaleTimeString(),
        content: `Error: ${error.message}`
      })
      ElMessage.error('代码执行出错')
    }
  } else {
    logs.value.push({
      type: 'info',
      time: new Date().toLocaleTimeString(),
      content: `当前语言 ${language.value} 不支持在线运行，仅支持编辑和预览`
    })
    ElMessage.info('仅 JavaScript 支持在线运行')
  }
}
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: var(--bg-secondary);
  min-height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
}

.content-wrapper {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.section-header {
  padding: 20px 24px;
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.header-main {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-area {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .title-icon {
    color: var(--color-primary);
  }
  
  .title-text {
    display: flex;
    flex-direction: column;
    gap: 2px;
    
    .main-title {
      font-size: 18px;
      font-weight: 600;
      color: var(--text-primary);
      line-height: 1.3;
    }
    
    .sub-title {
      font-size: 12px;
      color: var(--text-tertiary);
    }
  }
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .action-select {
    width: 130px;
  }
}

.editor-wrapper {
  flex: 1;
  min-height: 0;
}

.full-height {
  height: 100%;
}

.editor-card,
.output-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.editor-container {
  flex: 1;
  min-height: 500px;
}

.output-container {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #1e1e1e;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  line-height: 1.6;
  min-height: 500px;
}

.log-item {
  margin-bottom: 8px;
  padding: 8px;
  border-radius: 4px;

  &.log {
    color: #d4d4d4;
    background: rgba(255, 255, 255, 0.05);
  }

  &.error {
    color: #f48771;
    background: rgba(244, 135, 113, 0.1);
  }

  &.info {
    color: #4ec9b0;
    background: rgba(78, 201, 176, 0.1);
  }
}

.log-time {
  color: #858585;
  margin-right: 12px;
  font-size: 12px;
}

.log-content {
  white-space: pre-wrap;
  word-break: break-all;
}

.empty-output {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #666;

  .el-icon {
    font-size: 48px;
    margin-bottom: 16px;
  }

  p {
    font-size: 14px;
  }
}

@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-actions {
    width: 100%;
    flex-wrap: wrap;
    
    .action-select {
      flex: 1;
      min-width: 120px;
    }
  }
  
  .editor-wrapper {
    .el-row {
      flex-direction: column;
    }
    
    .el-col {
      width: 100% !important;
      max-width: 100% !important;
      flex: none !important;
    }
  }
}
</style>
