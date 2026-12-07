<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 页面标题和搜索 -->
      <div class="page-header">
        <div class="header-left">
          <div class="title-area">
            <el-icon :size="22" class="title-icon"><Grid /></el-icon>
            <div class="title-text">
              <span class="main-title">拖拽排序看板</span>
              <span class="sub-title">类似 Trello 的看板视图，支持拖拽排序</span>
            </div>
          </div>
        </div>
        <div class="header-right">
          <el-input
            v-model="searchQuery"
            placeholder="搜索任务..."
            clearable
            class="search-input"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="filterPriority" placeholder="优先级" clearable class="filter-select">
            <el-option label="高优先级" value="高" />
            <el-option label="中优先级" value="中" />
            <el-option label="低优先级" value="低" />
          </el-select>
          <el-button type="primary" @click="openAddTaskDialog()">
            <el-icon><Plus /></el-icon>新增任务
          </el-button>
        </div>
      </div>

      <div class="kanban-board">
        <div
          v-for="column in columns"
          :key="column.id"
          class="kanban-column"
          :data-status="column.status"
        >
          <div class="column-header">
            <div class="column-title">
              <el-tag :type="column.tagType" size="small">{{ column.name }}</el-tag>
              <span class="task-count">{{ getFilteredTasks(column).length }}</span>
            </div>
            <el-dropdown>
              <el-icon class="more-icon"><MoreFilled /></el-icon>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="editColumn(column)">
                    <el-icon><Edit /></el-icon>编辑
                  </el-dropdown-item>
                  <el-dropdown-item @click="clearColumn(column)">
                    <el-icon><Delete /></el-icon>清空
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>

          <div class="column-content" :data-status="column.status">
            <div
              v-for="task in getFilteredTasks(column)"
              :key="task.id"
              class="kanban-card"
              :data-task-id="task.id"
              @click="viewTaskDetail(task)"
            >
              <div class="card-header">
                <el-tag :type="getPriorityType(task.priority)" size="small">{{ task.priority }}</el-tag>
                <el-dropdown @command="(cmd: string) => handleCardCommand(cmd, task, column)" @click.stop>
                  <el-icon class="more-icon" @click.stop><MoreFilled /></el-icon>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="edit">
                        <el-icon><Edit /></el-icon>编辑
                      </el-dropdown-item>
                      <el-dropdown-item command="top">
                        <el-icon><Top /></el-icon>置顶
                      </el-dropdown-item>
                      <el-dropdown-item command="delete" divided>
                        <el-icon><Delete /></el-icon>删除
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
              <div class="card-title">{{ task.title }}</div>
              <div class="card-desc">{{ task.description }}</div>
              <div class="card-footer">
                <div class="card-tags">
                  <el-tag
                    v-for="tag in task.tags"
                    :key="tag"
                    size="small"
                    effect="plain"
                  >{{ tag }}</el-tag>
                </div>
                <div class="card-meta">
                  <div class="assignees">
                    <el-avatar
                      v-for="(assignee, idx) in task.assignees?.slice(0, 3)"
                      :key="idx"
                      :size="24"
                      :src="assignee.avatar"
                      :title="assignee.name"
                      class="assignee-avatar"
                    />
                    <el-avatar v-if="task.assignees?.length > 3" :size="24" class="more-assignees">
                      +{{ task.assignees.length - 3 }}
                    </el-avatar>
                  </div>
                  <span class="deadline" :class="{ overdue: isOverdue(task.deadline) }">
                    <el-icon><Calendar /></el-icon>
                    {{ formatDate(task.deadline) }}
                  </span>
                </div>
              </div>
              <div v-if="task.progress !== undefined" class="card-progress">
                <el-progress :percentage="task.progress" :status="task.progress === 100 ? 'success' : ''" />
              </div>
            </div>
          </div>

          <div class="column-footer">
            <el-button text @click="openAddTaskDialog(column)">
              <el-icon><Plus /></el-icon>添加任务
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增/编辑任务弹窗 -->
    <el-dialog
      v-model="taskDialogVisible"
      :title="isEditMode ? '编辑任务' : '新增任务'"
      width="600px"
    >
      <el-form ref="taskFormRef" :model="taskForm" :rules="taskRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="taskForm.title" placeholder="请输入任务标题" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="taskForm.description" type="textarea" :rows="3" placeholder="请输入任务描述" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-select v-model="taskForm.priority" placeholder="请选择优先级" style="width: 100%">
                <el-option label="高" value="高" />
                <el-option label="中" value="中" />
                <el-option label="低" value="低" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="截止日期" prop="deadline">
              <el-date-picker v-model="taskForm.deadline" type="date" placeholder="选择日期" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="标签">
          <el-select v-model="taskForm.tags" multiple placeholder="请选择标签" style="width: 100%">
            <el-option label="设计" value="设计" />
            <el-option label="开发" value="开发" />
            <el-option label="测试" value="测试" />
            <el-option label="文档" value="文档" />
            <el-option label="紧急" value="紧急" />
            <el-option label="UI" value="UI" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="taskForm.assigneeIds" multiple placeholder="请选择负责人" style="width: 100%">
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="user.name"
              :value="user.id"
            >
              <el-avatar :size="20" :src="user.avatar" style="margin-right: 8px" />
              {{ user.name }}
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="进度">
          <el-slider v-model="taskForm.progress" :max="100" show-input />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="taskDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTask">确定</el-button>
      </template>
    </el-dialog>

    <!-- 任务详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="任务详情" width="500px">
      <div v-if="currentTask" class="task-detail">
        <div class="detail-header">
          <h3>{{ currentTask.title }}</h3>
          <el-tag :type="getPriorityType(currentTask.priority)">{{ currentTask.priority }}</el-tag>
        </div>
        <div class="detail-section">
          <label>描述：</label>
          <p>{{ currentTask.description || '暂无描述' }}</p>
        </div>
        <div class="detail-section">
          <label>标签：</label>
          <el-tag v-for="tag in currentTask.tags" :key="tag" size="small" effect="plain" style="margin-right: 5px">
            {{ tag }}
          </el-tag>
        </div>
        <div class="detail-section">
          <label>负责人：</label>
          <div class="assignee-list">
            <div v-for="assignee in currentTask.assignees" :key="assignee.id" class="assignee-item">
              <el-avatar :size="32" :src="assignee.avatar" />
              <span>{{ assignee.name }}</span>
            </div>
          </div>
        </div>
        <div class="detail-section">
          <label>截止日期：</label>
          <span>{{ formatDate(currentTask.deadline) }}</span>
        </div>
        <div class="detail-section">
          <label>进度：</label>
          <el-progress :percentage="currentTask.progress || 0" />
        </div>
      </div>
    </el-dialog>

    <!-- 编辑列名弹窗 -->
    <el-dialog v-model="columnDialogVisible" title="编辑列" width="400px">
      <el-form label-width="80px">
        <el-form-item label="列名称">
          <el-input v-model="editingColumn.name" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="columnDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveColumn">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Grid, Plus, MoreFilled, Edit, Delete, Search, Top, Calendar } from '@element-plus/icons-vue'
import Sortable from 'sortablejs'
import type { FormInstance, FormRules } from 'element-plus'

interface Assignee {
  id: string
  name: string
  avatar: string
}

interface Task {
  id: string
  title: string
  description: string
  priority: string
  tags: string[]
  assignees: Assignee[]
  deadline: Date
  progress: number
}

interface Column {
  id: string
  name: string
  status: string
  tagType: any
  tasks: Task[]
}

const columns = ref<Column[]>([
  {
    id: 'todo',
    name: '待处理',
    status: 'todo',
    tagType: 'info',
    tasks: [
      { id: '1', title: '设计首页UI', description: '完成系统首页的界面设计，包括导航栏、侧边栏和主内容区', priority: '高', tags: ['设计', 'UI'], assignees: [{ id: '1', name: '张三', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' }], deadline: new Date('2024-02-20'), progress: 30 },
      { id: '2', title: '编写API文档', description: '整理并编写接口文档，包含所有RESTful API的详细说明', priority: '中', tags: ['文档'], assignees: [{ id: '2', name: '李四', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' }], deadline: new Date('2024-02-25'), progress: 0 },
    ]
  },
  {
    id: 'doing',
    name: '进行中',
    status: 'doing',
    tagType: 'primary',
    tasks: [
      { id: '3', title: '开发用户模块', description: '实现用户的CRUD功能，包括注册、登录、权限管理', priority: '高', tags: ['开发', '后端'], assignees: [{ id: '3', name: '王五', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' }, { id: '4', name: '赵六', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' }], deadline: new Date('2024-02-18'), progress: 60 },
    ]
  },
  {
    id: 'review',
    name: '审核中',
    status: 'review',
    tagType: 'warning',
    tasks: [
      { id: '4', title: '代码审查', description: '审查新功能的代码质量，确保符合编码规范', priority: '中', tags: ['代码审查'], assignees: [{ id: '1', name: '张三', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' }], deadline: new Date('2024-02-15'), progress: 80 },
    ]
  },
  {
    id: 'done',
    name: '已完成',
    status: 'done',
    tagType: 'success',
    tasks: [
      { id: '5', title: '项目初始化', description: '完成项目的基础架构搭建，包括技术选型、环境配置', priority: '高', tags: ['架构'], assignees: [{ id: '2', name: '李四', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' }], deadline: new Date('2024-02-10'), progress: 100 },
    ]
  }
])

const userList = ref<Assignee[]>([
  { id: '1', name: '张三', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' },
  { id: '2', name: '李四', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' },
  { id: '3', name: '王五', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' },
  { id: '4', name: '赵六', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' },
  { id: '5', name: '钱七', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' },
])

// 搜索和筛选
const searchQuery = ref('')
const filterPriority = ref('')

const getFilteredTasks = (column: Column) => {
  return column.tasks.filter(task => {
    const matchSearch = !searchQuery.value || 
      task.title.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      task.description.toLowerCase().includes(searchQuery.value.toLowerCase())
    const matchPriority = !filterPriority.value || task.priority === filterPriority.value
    return matchSearch && matchPriority
  })
}

const getPriorityType = (priority: string) => {
  const types: Record<string, any> = { '高': 'danger', '中': 'warning', '低': 'info' }
  return types[priority] || 'info'
}

const formatDate = (date: Date) => {
  return new Date(date).toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

const isOverdue = (date: Date) => {
  return new Date(date) < new Date() && new Date(date).toDateString() !== new Date().toDateString()
}

// 任务弹窗
const taskDialogVisible = ref(false)
const isEditMode = ref(false)
const taskFormRef = ref<FormInstance>()
const currentColumn = ref<Column | null>(null)
const editingTaskId = ref<string>('')

const taskForm = ref({
  title: '',
  description: '',
  priority: '中',
  tags: [] as string[],
  deadline: null as Date | null,
  assigneeIds: [] as string[],
  progress: 0
})

const taskRules: FormRules = {
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  deadline: [{ required: true, message: '请选择截止日期', trigger: 'change' }]
}

const openAddTaskDialog = (column?: Column) => {
  isEditMode.value = false
  currentColumn.value = column || null
  editingTaskId.value = ''
  taskForm.value = {
    title: '',
    description: '',
    priority: '中',
    tags: [],
    deadline: null,
    assigneeIds: [],
    progress: 0
  }
  taskDialogVisible.value = true
}

const saveTask = async () => {
  await taskFormRef.value?.validate((valid) => {
    if (!valid) return

    const assignees = userList.value.filter(u => taskForm.value.assigneeIds.includes(u.id))
    
    if (isEditMode.value) {
      // 编辑模式
      columns.value.forEach(col => {
        const task = col.tasks.find(t => t.id === editingTaskId.value)
        if (task) {
          Object.assign(task, {
            title: taskForm.value.title,
            description: taskForm.value.description,
            priority: taskForm.value.priority,
            tags: taskForm.value.tags,
            deadline: taskForm.value.deadline,
            assignees,
            progress: taskForm.value.progress
          })
        }
      })
      ElMessage.success('任务更新成功')
    } else {
      // 新增模式
      const newTask: Task = {
        id: Date.now().toString(),
        title: taskForm.value.title,
        description: taskForm.value.description,
        priority: taskForm.value.priority,
        tags: taskForm.value.tags,
        deadline: taskForm.value.deadline || new Date(),
        assignees,
        progress: taskForm.value.progress
      }
      
      if (currentColumn.value) {
        currentColumn.value.tasks.push(newTask)
      } else {
        columns.value[0].tasks.push(newTask)
      }
      ElMessage.success('任务添加成功')
    }
    
    taskDialogVisible.value = false
  })
}

// 任务详情
const detailDialogVisible = ref(false)
const currentTask = ref<Task | null>(null)

const viewTaskDetail = (task: Task) => {
  currentTask.value = task
  detailDialogVisible.value = true
}

// 卡片操作
const handleCardCommand = (command: string, task: Task, column: Column) => {
  switch (command) {
    case 'edit':
      isEditMode.value = true
      editingTaskId.value = task.id
      currentColumn.value = column
      taskForm.value = {
        title: task.title,
        description: task.description,
        priority: task.priority,
        tags: [...task.tags],
        deadline: task.deadline,
        assigneeIds: task.assignees.map(a => a.id),
        progress: task.progress || 0
      }
      taskDialogVisible.value = true
      break
    case 'top':
      const index = column.tasks.findIndex(t => t.id === task.id)
      if (index > -1) {
        const [item] = column.tasks.splice(index, 1)
        column.tasks.unshift(item)
        ElMessage.success('已置顶')
      }
      break
    case 'delete':
      deleteTask(task, column)
      break
  }
}

// 列操作
const columnDialogVisible = ref(false)
const editingColumn = ref<Column>({} as Column)

const editColumn = (column: Column) => {
  editingColumn.value = column
  columnDialogVisible.value = true
}

const saveColumn = () => {
  columnDialogVisible.value = false
  ElMessage.success('列名更新成功')
}

const clearColumn = (column: Column) => {
  ElMessageBox.confirm(`确定清空 "${column.name}" 的所有任务吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    column.tasks = []
    ElMessage.success('已清空')
  })
}

const deleteTask = (task: Task, column: Column) => {
  ElMessageBox.confirm(`确定删除任务 "${task.title}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = column.tasks.findIndex(t => t.id === task.id)
    if (index > -1) {
      column.tasks.splice(index, 1)
      ElMessage.success('删除成功')
    }
  })
}

// 初始化拖拽
const initSortable = () => {
  columns.value.forEach(column => {
    const el = document.querySelector(`.column-content[data-status="${column.status}"]`)
    if (!el) return

    Sortable.create(el as HTMLElement, {
      group: 'kanban',
      animation: 150,
      ghostClass: 'kanban-ghost',
      chosenClass: 'kanban-chosen',
      dragClass: 'kanban-drag',
      delay: 100,
      delayOnTouchOnly: true,
      onEnd: (evt: any) => {
        const { from, to, oldIndex, newIndex } = evt
        if (from === to && oldIndex === newIndex) return

        const fromStatus = from.getAttribute('data-status')
        const toStatus = to.getAttribute('data-status')
        const fromColumn = columns.value.find(c => c.status === fromStatus)
        const toColumn = columns.value.find(c => c.status === toStatus)

        if (fromColumn && toColumn) {
          const [task] = fromColumn.tasks.splice(oldIndex, 1)
          toColumn.tasks.splice(newIndex, 0, task)
          
          // 如果移动到已完成列，自动设置进度为100%
          if (toColumn.status === 'done' && task.progress < 100) {
            task.progress = 100
          }
          
          ElMessage.success(`任务移动到: ${toColumn.name}`)
        }
      }
    })
  })
}

onMounted(() => {
  nextTick(() => {
    initSortable()
  })
})
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: var(--bg-secondary);
  min-height: calc(100vh - 120px);
}

.content-wrapper {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 160px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 16px;
}

.header-left {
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
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .search-input {
    width: 200px;
  }
  
  .filter-select {
    width: 120px;
  }
}

.kanban-board {
  display: flex;
  gap: 20px;
  overflow-x: auto;
  padding-bottom: 20px;
  flex: 1;

  .kanban-column {
    flex: 0 0 320px;
    background: var(--bg-primary);
    border-radius: var(--radius-xl);
    border: 1px solid var(--border-light);
    box-shadow: var(--shadow-sm);
    display: flex;
    flex-direction: column;
    max-height: 100%;

    .column-header {
      padding: 16px 20px;
      border-bottom: 1px solid var(--border-light);
      display: flex;
      justify-content: space-between;
      align-items: center;
      background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-primary) 100%);

      .column-title {
        display: flex;
        align-items: center;
        gap: 8px;

        .task-count {
          background: var(--bg-secondary);
          padding: 2px 8px;
          border-radius: 10px;
          font-size: 12px;
          color: var(--text-secondary);
        }
      }

      .more-icon {
        cursor: pointer;
        color: var(--text-tertiary);
        padding: 4px;
        border-radius: 4px;
        transition: all 0.3s;

        &:hover {
          background: var(--primary-50);
          color: var(--color-primary);
        }
      }
    }

    .column-content {
      flex: 1;
      overflow-y: auto;
      padding: 12px;
      min-height: 100px;

      .kanban-card {
        background: var(--bg-primary);
        border: 1px solid var(--border-light);
        border-radius: var(--radius-lg);
        padding: 14px;
        margin-bottom: 10px;
        cursor: pointer;
        transition: all 0.3s;

        &:hover {
          box-shadow: var(--shadow-md);
          border-color: var(--color-primary);
        }

        .card-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;

          .more-icon {
            cursor: pointer;
            color: var(--text-tertiary);
            padding: 4px;
            border-radius: 4px;
            transition: all 0.3s;

            &:hover {
              background: var(--primary-50);
              color: var(--color-primary);
            }
          }
        }

        .card-title {
          font-weight: 600;
          color: var(--text-primary);
          margin-bottom: 6px;
          font-size: 15px;
        }

        .card-desc {
          font-size: 13px;
          color: var(--text-secondary);
          margin-bottom: 10px;
          line-height: 1.5;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
          overflow: hidden;
        }

        .card-footer {
          .card-tags {
            display: flex;
            gap: 6px;
            margin-bottom: 8px;
            flex-wrap: wrap;
          }

          .card-meta {
            display: flex;
            justify-content: space-between;
            align-items: center;

            .assignees {
              display: flex;
              align-items: center;

              .assignee-avatar {
                margin-left: -8px;
                border: 2px solid var(--bg-primary);
                
                &:first-child {
                  margin-left: 0;
                }
              }

              .more-assignees {
                margin-left: -8px;
                background: var(--bg-tertiary);
                color: var(--text-secondary);
                font-size: 12px;
                border: 2px solid var(--bg-primary);
              }
            }

            .deadline {
              font-size: 12px;
              color: var(--text-tertiary);
              display: flex;
              align-items: center;
              gap: 4px;

              &.overdue {
                color: var(--error-500);
              }
            }
          }
        }

        .card-progress {
          margin-top: 10px;
        }
      }
    }

    .column-footer {
      padding: 12px;
      border-top: 1px solid var(--border-light);
    }
  }
}

// 任务详情样式
.task-detail {
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 1px solid var(--border-light);

    h3 {
      margin: 0;
      font-size: 18px;
      color: var(--text-primary);
    }
  }

  .detail-section {
    margin-bottom: 15px;

    label {
      font-weight: 600;
      color: var(--text-secondary);
      display: block;
      margin-bottom: 5px;
    }

    p {
      margin: 0;
      color: var(--text-primary);
      line-height: 1.6;
    }

    .assignee-list {
      display: flex;
      gap: 10px;
      flex-wrap: wrap;

      .assignee-item {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 5px 10px;
        background: var(--bg-secondary);
        border-radius: 20px;
      }
    }
  }
}

// 拖拽样式
.kanban-ghost {
  opacity: 0.5;
  background: var(--bg-secondary) !important;
  border: 2px dashed var(--color-primary) !important;
}

.kanban-chosen {
  background: var(--primary-50) !important;
}

.kanban-drag {
  opacity: 0.9;
  transform: rotate(2deg);
  box-shadow: var(--shadow-xl) !important;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-right {
    width: 100%;
    flex-wrap: wrap;
    
    .search-input,
    .filter-select {
      flex: 1;
      min-width: 120px;
    }
  }
}
</style>
