<template>
  <router-view />
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  width: 100%;
  height: 100vh;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* 全局卡片样式 */
.el-card {
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: #1e293b !important;
  transition: all 0.3s ease;
}

.el-card__body {
  background: #1e293b !important;
  color: #e2e8f0 !important;
}

.el-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  border-color: rgba(255, 255, 255, 0.15);
}

/* 全局按钮样式 */
.el-button {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.el-button--default {
  background: #1e293b !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  color: #e2e8f0 !important;
}

.el-button--default:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  border-color: rgba(245, 158, 11, 0.3) !important;
  color: #f1f5f9 !important;
}

.el-button--small {
  background: #1e293b !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  color: #e2e8f0 !important;
}

.el-button--small:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  border-color: rgba(245, 158, 11, 0.3) !important;
}

.el-button--success {
  background: rgba(34, 197, 94, 0.2) !important;
  border-color: rgba(34, 197, 94, 0.3) !important;
  color: #4ade80 !important;
}

.el-button--success:hover {
  background: rgba(34, 197, 94, 0.3) !important;
  border-color: rgba(34, 197, 94, 0.5) !important;
  color: #86efac !important;
}

.el-button--danger {
  background: rgba(239, 68, 68, 0.2) !important;
  border-color: rgba(239, 68, 68, 0.3) !important;
  color: #f87171 !important;
}

.el-button--danger:hover {
  background: rgba(239, 68, 68, 0.3) !important;
  border-color: rgba(239, 68, 68, 0.5) !important;
  color: #fca5a5 !important;
}

.el-button.is-disabled {
  background: rgba(255, 255, 255, 0.05) !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  color: #64748b !important;
  opacity: 0.5;
}

.el-button.is-plain {
  background: transparent !important;
  border-color: rgba(255, 255, 255, 0.2) !important;
  color: #e2e8f0 !important;
}

.el-button.is-plain:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  border-color: rgba(245, 158, 11, 0.3) !important;
  color: #f59e0b !important;
}

.el-button--primary {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.3);
}

.el-button--primary:hover {
  background: linear-gradient(135deg, #d97706 0%, #b45309 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 16px rgba(245, 158, 11, 0.4);
}

/* 全局输入框样式 */
.el-input__wrapper {
  border-radius: 8px;
  transition: all 0.3s ease;
  background: #1e293b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.el-input__wrapper:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  border-color: rgba(245, 158, 11, 0.3) !important;
}

.el-input__wrapper.is-focus {
  border-color: rgba(245, 158, 11, 0.5) !important;
  box-shadow: 0 0 0 2px rgba(245, 158, 11, 0.1) !important;
}

.el-input__inner {
  color: #e2e8f0 !important;
  background: transparent !important;
}

.el-input__inner::placeholder {
  color: #64748b !important;
}

/* 全局表格样式 */
.el-table {
  border-radius: 8px;
  overflow: hidden;
  background: #0f172a !important;
  color: #e2e8f0 !important;
  table-layout: auto !important;
}

.el-table__header-wrapper {
  overflow: visible !important;
}

.el-table__header {
  table-layout: auto !important;
}

.el-table__body {
  table-layout: auto !important;
}

/* 确保单元格内容不重叠 */
.el-table__cell {
  box-sizing: border-box !important;
  overflow: hidden !important;
  text-overflow: ellipsis !important;
  padding: 10px 8px !important;
  word-break: break-word !important;
  min-width: 0 !important;
  max-width: 100% !important;
}

.el-table__header .el-table__cell {
  white-space: nowrap !important;
  padding: 10px 8px !important;
}

.el-table__body .el-table__cell {
  word-break: break-word !important;
  padding: 10px 8px !important;
}

/* 防止内容溢出和重叠 */
.el-table__cell > * {
  max-width: 100% !important;
  overflow: hidden !important;
  text-overflow: ellipsis !important;
}

.el-table th {
  background: linear-gradient(135deg, #334155 0%, #1e293b 100%) !important;
  color: #f1f5f9 !important;
  font-weight: 700 !important;
  font-size: 14px !important;
  border-bottom: 2px solid rgba(245, 158, 11, 0.3) !important;
  padding: 10px 8px !important;
  text-align: left !important;
  letter-spacing: 0.5px !important;
  line-height: 1.4 !important;
  white-space: nowrap !important;
  overflow: hidden !important;
  text-overflow: ellipsis !important;
  box-sizing: border-box !important;
}

/* 强制所有设置了align="center"的列表头居中 - 使用最高优先级 */
.el-table__header th.is-center,
.el-table__header-wrapper th.is-center,
.el-table__header .el-table__cell.is-center,
.el-table__header-wrapper .el-table__cell.is-center,
.el-table__header th[class*="is-center"],
.el-table__header-wrapper th[class*="is-center"],
.el-table__header .el-table__cell[class*="is-center"],
.el-table__header-wrapper .el-table__cell[class*="is-center"] {
  text-align: center !important;
}

.el-table td {
  text-align: left !important;
  padding: 10px 8px !important;
  line-height: 1.4 !important;
}

/* Element Plus表格列对齐 - 强制居中，使用最高优先级的选择器 */
.el-table__header th.is-center,
.el-table__body td.is-center,
.el-table th.is-center,
.el-table td.is-center,
.el-table__header-wrapper th.is-center,
.el-table__body-wrapper td.is-center,
.el-table__header th[class*="center"],
.el-table__body td[class*="center"],
.el-table th[class*="center"],
.el-table td[class*="center"],
.el-table__header .el-table__cell.is-center,
.el-table__body .el-table__cell.is-center,
.el-table__header-wrapper .el-table__cell.is-center,
.el-table__body-wrapper .el-table__cell.is-center {
  text-align: center !important;
}

/* 强制表头单元格对齐 - 使用更具体的选择器确保优先级 */
.el-table__header th.is-center,
.el-table__header-wrapper th.is-center,
.el-table__header .el-table__cell.is-center,
.el-table__header-wrapper .el-table__cell.is-center {
  text-align: center !important;
}

/* Element Plus表格列对齐 - 当列设置了align="right"时 */
.el-table__header th.is-right,
.el-table__body td.is-right,
.el-table th.is-right,
.el-table td.is-right,
.el-table__header-wrapper th.is-right,
.el-table__body-wrapper td.is-right {
  text-align: right !important;
}

/* 固定列（通常是操作列）强制居中对齐 */
.el-table__fixed-right th,
.el-table__fixed-right td,
.el-table__fixed-right-patch th,
.el-table__fixed-right-patch td {
  text-align: center !important;
}

/* 通过nth-child选择器匹配操作列（最后一列） */
.el-table__header tr th:last-child,
.el-table__body tr td:last-child {
  /* 不强制，让align属性控制 */
}

/* 成绩列强制居中 - 通过列索引或类名 */
.el-table__header th:nth-child(4),
.el-table__header th:nth-child(5),
.el-table__header th:nth-child(6),
.el-table__body td:nth-child(4),
.el-table__body td:nth-child(5),
.el-table__body td:nth-child(6) {
  /* 仅在Grades表格中应用，通过更具体的选择器 */
}

.el-table th:first-child {
  border-top-left-radius: 8px;
}

.el-table th:last-child {
  border-top-right-radius: 8px;
}

.el-table td {
  background: #0f172a !important;
  color: #e2e8f0 !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05) !important;
  padding: 12px 10px !important;
  line-height: 1.5 !important;
  box-sizing: border-box !important;
}

.el-table tr {
  background: #0f172a !important;
}

.el-table__body tr {
  background: #0f172a !important;
}

.el-table__body tr:nth-child(even) {
  background: #1e293b !important;
}

.el-table__body tr:nth-child(even) td {
  background: #1e293b !important;
  color: #e2e8f0 !important;
}

.el-table__body tr:nth-child(odd) {
  background: #0f172a !important;
}

.el-table__body tr:nth-child(odd) td {
  background: #0f172a !important;
  color: #e2e8f0 !important;
}

.el-table__body tr td {
  color: #e2e8f0 !important;
}

.el-table--striped .el-table__body tr.el-table__row--striped td {
  background: #1e293b !important;
  color: #e2e8f0 !important;
}

.el-table--striped .el-table__body tr.el-table__row--striped:hover td {
  background: rgba(245, 158, 11, 0.15) !important;
  color: #f1f5f9 !important;
}

.el-table__body tr:hover td {
  background: rgba(245, 158, 11, 0.15) !important;
  color: #f1f5f9 !important;
}

.el-table__body tr:nth-child(even):hover td {
  background: rgba(245, 158, 11, 0.15) !important;
  color: #f1f5f9 !important;
}

.el-table__empty-block {
  background: #0f172a !important;
}

.el-table__empty-text {
  color: #94a3b8 !important;
}

/* 全局标签样式 */
.el-tag {
  border-radius: 6px;
  font-weight: 500;
  background: rgba(148, 163, 184, 0.2) !important;
  border-color: rgba(148, 163, 184, 0.3) !important;
  color: #94a3b8 !important;
}

.el-tag--warning {
  background: rgba(245, 158, 11, 0.2) !important;
  border-color: rgba(245, 158, 11, 0.3) !important;
  color: #fbbf24 !important;
}

.el-tag--danger {
  background: rgba(239, 68, 68, 0.2) !important;
  border-color: rgba(239, 68, 68, 0.3) !important;
  color: #f87171 !important;
}

.el-tag--success {
  background: rgba(34, 197, 94, 0.2) !important;
  border-color: rgba(34, 197, 94, 0.3) !important;
  color: #4ade80 !important;
}

.el-tag--info {
  background: rgba(148, 163, 184, 0.2) !important;
  border-color: rgba(148, 163, 184, 0.3) !important;
  color: #94a3b8 !important;
}

/* 全局选择框样式 */
.el-select {
  background: transparent !important;
}

.el-select .el-input {
  background: transparent !important;
}

.el-select .el-input__wrapper {
  background: #1e293b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.el-select .el-input__inner {
  color: #e2e8f0 !important;
  background: transparent !important;
}

.el-select .el-input__suffix {
  color: #94a3b8 !important;
}

.el-select .el-input__suffix:hover {
  color: #f59e0b !important;
}

.el-select.is-focus .el-input__wrapper {
  border-color: rgba(245, 158, 11, 0.5) !important;
  box-shadow: 0 0 0 2px rgba(245, 158, 11, 0.1) !important;
}

.el-select-dropdown {
  background: #1e293b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.el-select-dropdown__item {
  color: #e2e8f0 !important;
  background: transparent !important;
}

.el-select-dropdown__item:hover {
  background: rgba(255, 255, 255, 0.1) !important;
}

.el-select-dropdown__item.selected {
  color: #f59e0b !important;
  background: rgba(245, 158, 11, 0.15) !important;
}

/* 确保选择框本身没有白色背景 */
.el-select__wrapper {
  background: #1e293b !important;
}

.el-select__selected-item {
  color: #e2e8f0 !important;
}

.el-select__placeholder {
  color: #64748b !important;
}

/* 全局表单样式 */
.el-form-item__label {
  color: #cbd5e1 !important;
}

.el-radio-group {
  color: #e2e8f0;
}

.el-radio__label {
  color: #e2e8f0 !important;
}

.el-radio__input.is-checked .el-radio__inner {
  background: #f59e0b !important;
  border-color: #f59e0b !important;
}

.el-radio__inner {
  background: #1e293b !important;
  border-color: rgba(255, 255, 255, 0.2) !important;
}

.el-radio__input.is-checked .el-radio__inner::after {
  background: white !important;
}

.el-radio__label {
  color: #e2e8f0 !important;
}

/* 开关组件样式 */
.el-switch {
  --el-switch-on-color: #f59e0b !important;
  --el-switch-off-color: #475569 !important;
}

.el-switch__core {
  background: #475569 !important;
}

.el-switch.is-checked .el-switch__core {
  background: #f59e0b !important;
}

/* 对话框遮罩层 */
.el-overlay {
  background: rgba(0, 0, 0, 0.7) !important;
}

.el-overlay-dialog {
  background: transparent !important;
}

.el-input-number {
  width: 100%;
}

.el-input-number .el-input__wrapper {
  background: #1e293b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.el-input-number .el-input__inner {
  color: #e2e8f0 !important;
}

.el-input-number__decrease,
.el-input-number__increase {
  background: #1e293b !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  color: #e2e8f0 !important;
}

.el-input-number__decrease:hover,
.el-input-number__increase:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  color: #f59e0b !important;
}

/* 日期选择器样式 */
.el-date-editor {
  background: #1e293b !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
}

.el-date-editor .el-input__wrapper {
  background: #1e293b !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
}

.el-date-editor .el-input__inner {
  color: #e2e8f0 !important;
}

.el-date-editor:hover .el-input__wrapper {
  border-color: rgba(245, 158, 11, 0.3) !important;
}

.el-date-editor.is-active .el-input__wrapper {
  border-color: rgba(245, 158, 11, 0.5) !important;
  box-shadow: 0 0 0 2px rgba(245, 158, 11, 0.1) !important;
}

.el-picker__popper {
  background: #1e293b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.el-picker-panel {
  background: #1e293b !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
}

.el-picker-panel__header {
  color: #e2e8f0 !important;
}

.el-picker-panel__content {
  color: #e2e8f0 !important;
}

.el-date-table td {
  color: #e2e8f0 !important;
}

.el-date-table td.available:hover {
  color: #f59e0b !important;
}

.el-date-table td.current:not(.disabled) {
  color: #f59e0b !important;
}

.el-date-table td.today span {
  color: #f59e0b !important;
  font-weight: 700;
}

.el-picker-panel__icon-btn {
  color: #e2e8f0 !important;
}

.el-picker-panel__icon-btn:hover {
  color: #f59e0b !important;
}

.el-date-table td.in-range span {
  background: rgba(245, 158, 11, 0.1) !important;
}

.el-date-table td.start-date span,
.el-date-table td.end-date span {
  background: #f59e0b !important;
  color: white !important;
}

.el-date-table td.available {
  color: #e2e8f0 !important;
}

.el-date-table td.disabled {
  color: #64748b !important;
}

.el-year-table td,
.el-month-table td {
  color: #e2e8f0 !important;
}

.el-year-table td.available:hover,
.el-month-table td.available:hover {
  color: #f59e0b !important;
}

.el-year-table td.current:not(.disabled),
.el-month-table td.current:not(.disabled) {
  color: #f59e0b !important;
}

/* 确保所有输入框组件都没有白色背景 */
.el-input,
.el-select,
.el-date-editor,
.el-input-number {
  background: transparent !important;
}

.el-input__wrapper,
.el-select .el-input__wrapper,
.el-date-editor .el-input__wrapper,
.el-input-number .el-input__wrapper {
  background: #1e293b !important;
}

.el-textarea__inner {
  background: #1e293b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  color: #e2e8f0 !important;
}

.el-textarea__inner:hover {
  border-color: rgba(245, 158, 11, 0.3) !important;
}

.el-textarea__inner:focus {
  border-color: rgba(245, 158, 11, 0.5) !important;
  box-shadow: 0 0 0 2px rgba(245, 158, 11, 0.1) !important;
}

.el-textarea__inner::placeholder {
  color: #64748b !important;
}

/* 全局对话框样式 */
.el-dialog {
  border-radius: 16px;
  overflow: hidden;
  background: #1e293b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.el-dialog__header {
  background: #1e293b !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1) !important;
  padding: 20px 24px !important;
}

.el-dialog__title {
  font-weight: 600;
  color: #f1f5f9 !important;
}

.el-dialog__headerbtn {
  color: #cbd5e1 !important;
}

.el-dialog__headerbtn:hover {
  color: #f59e0b !important;
}

.el-dialog__close {
  color: #cbd5e1 !important;
}

.el-dialog__close:hover {
  color: #f59e0b !important;
}

.el-dialog__body {
  background: #1e293b !important;
  color: #e2e8f0 !important;
  padding: 24px !important;
}

.el-dialog__footer {
  background: #1e293b !important;
  border-top: 1px solid rgba(255, 255, 255, 0.1) !important;
  padding: 16px 24px !important;
}

/* 全局分页样式 */
.el-pagination {
  justify-content: flex-end;
  color: #e2e8f0;
}

.el-pagination .el-pager li {
  border-radius: 6px;
  margin: 0 4px;
  background: #1e293b !important;
  color: #e2e8f0 !important;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.el-pagination .el-pager li:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  color: #f59e0b !important;
}

.el-pagination .el-pager li.is-active {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%) !important;
  color: white !important;
  border-color: transparent;
}

.el-pagination button {
  background: #1e293b !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  color: #e2e8f0 !important;
}

.el-pagination button:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  color: #f59e0b !important;
}

.el-pagination .el-pagination__sizes {
  color: #cbd5e1 !important;
}

.el-pagination .el-pagination__sizes .el-select {
  background: transparent !important;
}

.el-pagination .el-pagination__sizes .el-select .el-input__wrapper {
  background: #1e293b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.el-pagination .el-pagination__sizes .el-select .el-input__inner {
  color: #e2e8f0 !important;
  background: transparent !important;
}

.el-pagination .el-pagination__sizes .el-select .el-input__suffix {
  color: #94a3b8 !important;
}

.el-pagination .el-pagination__sizes .el-select-dropdown {
  background: #1e293b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.el-pagination .el-pagination__jump {
  color: #e2e8f0;
}

.el-pagination .el-pagination__jump .el-input__wrapper {
  background: #1e293b !important;
}

.el-pagination .el-pagination__total {
  color: #cbd5e1;
}

/* 全局加载样式 */
.el-loading-mask {
  border-radius: 12px;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>

