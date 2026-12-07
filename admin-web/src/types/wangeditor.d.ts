declare module '@wangeditor/editor-for-vue' {
  import { Component } from 'vue'
  
  export const Editor: Component
  export const Toolbar: Component
}

declare module '@wangeditor/editor' {
  export interface IDomEditor {
    id: string
    isEmpty: () => boolean
    getHtml: () => string
    getText: () => string
    setHtml: (html: string) => void
    insertText: (text: string) => void
    clear: () => void
    destroy: () => void
    on: (event: string, callback: Function) => void
    off: (event: string, callback: Function) => void
    emit: (event: string, ...args: any[]) => void
    getElemsByType: (type: string) => any[]
    insertNode: (node: any) => void
    selection: any
  }

  export interface IEditorConfig {
    placeholder?: string
    readOnly?: boolean
    autoFocus?: boolean
    scroll?: boolean
    maxLength?: number
    onChange?: (editor: IDomEditor) => void
    onCreated?: (editor: IDomEditor) => void
    onDestroyed?: (editor: IDomEditor) => void
    onMaxLength?: (editor: IDomEditor) => void
    onFocus?: (editor: IDomEditor) => void
    onBlur?: (editor: IDomEditor) => void
    customAlert?: (info: string, type: string) => void
    customPaste?: (editor: IDomEditor, event: ClipboardEvent) => boolean
    MENU_CONF?: Record<string, any>
    EXTEND_CONF?: Record<string, any>
    hoverbarKeys?: Record<string, any>
    toolbarKeys?: string[]
    excludeKeys?: string[]
    mode?: 'default' | 'simple'
  }

  export interface IToolbarConfig {
    toolbarKeys?: string[]
    excludeKeys?: string[]
    insertKeys?: {
      index?: number
      keys?: string[]
    }
    mode?: 'default' | 'simple'
  }

  export function createEditor(config: IEditorConfig): IDomEditor
  export function createToolbar(config: IToolbarConfig): any
}
