<template>
	<router-view />
</template>
<script setup>
	import * as echarts from "echarts";
	import {
		provide
	} from "vue";
	provide("echarts", echarts);
	provide("baseUrl", process.env.VUE_APP_BASE_API)
	const debounce = (fn, delay) => {
		let timer = null;
		return function() {
			let context = this;
			let args = arguments;
			clearTimeout(timer);
			timer = setTimeout(function() {
				fn.apply(context, args);
			}, delay);
		}
	}
	
	const _ResizeObserver = window.ResizeObserver;
	window.ResizeObserver = class ResizeObserver extends _ResizeObserver {
		constructor(callback) {
			callback = debounce(callback, 16);
			super(callback);
		}
	}
</script>
<style lang="scss">
	#app {
		font-family: "PingFang SC", "Microsoft YaHei", "Helvetica Neue", Arial, sans-serif;
		-webkit-font-smoothing: antialiased;
		-moz-osx-font-smoothing: grayscale;
		// text-align: center;
		color: #4A4F4C;
	}
	// 按钮盒子
	.formModel_btn_box {
		display: flex;
		width: 100%;
		justify-content: center;
		align-items: center;
		// 取消按钮
		.formModel_cancel {
			border: 1px solid #E3E1DA;
			cursor: pointer;
			border-radius: 10px;
			padding: 0 24px;
			margin: 0 20px 0 0;
			outline: none;
			color: #6E7571;
			background: #F1F0EC;
			width: auto;
			font-size: 14px;
			min-width: 100px;
			height: 36px;
		}
		// 取消按钮-悬浮
		.formModel_cancel:hover {
			color: #6F8378;
			background: #EAF0EC;
			border-color: #C3D0C7;
		}
		// 确定按钮
		.formModel_confirm {
			border: 0;
			cursor: pointer;
			border-radius: 10px;
			padding: 0 24px;
			margin: 0 20px 0 0;
			outline: none;
			color: #fff;
			background: #8B9E92;
			width: auto;
			font-size: 14px;
			min-width: 100px;
			height: 36px;
		}
		// 确定按钮-悬浮
		.formModel_confirm:hover {
			color: #fff;
			background: #7C9084;
		}
	}
	.app-contain {
		background-color: #F1F0EC!important;
		padding: 10px 30px;
		margin: 0;
		min-height: 100vh;
		height: auto;
	}
	body {
		margin: 0;
		background: #F1F0EC;
	}
	* {
		box-sizing: border-box;
	}
	.el-select .el-input {
		font-size: inherit;
	}
	.el-input__inner {
		color: inherit;
	}
	nav {
		padding: 30px;

		a {
			font-weight: bold;
			color: #4a4f4c;

			&.router-link-exact-active {
				color: #8b9e92;
			}
		}
	}
</style>