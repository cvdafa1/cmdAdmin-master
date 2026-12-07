declare module '@/directives' {
  import type { App } from 'vue'
  export function setupDirectives(app: App): void
}

declare module '@/directives/permission' {
  import type { Directive } from 'vue'
  const permissionDirective: Directive
  export default permissionDirective
}
