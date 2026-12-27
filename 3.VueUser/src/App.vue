<template>
	<router-view />
</template>
<script>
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
	body {
		margin: 0;
		background: #F1F0EC;
	}
	* {
		box-sizing: border-box;
	}
	.app-contain {
		width: 100%;
		// padding: 0 8%;
		// box-sizing: border-box;
	}
	.section_title {
		padding: 0 20px;
		margin: 20px auto;
		color: #4A4F4C;
		font-weight: 600;
		letter-spacing: .5px;
		font-size: 18px;
		border-color: transparent;
		line-height: 52px;
		border-radius: 12px;
		background: #FAF9F6;
		box-shadow: 0 8px 24px rgba(74, 79, 76, .05);
		border-left: 4px solid #8B9E92;
		width: 100%;
		border-width: 0;
		border-style: solid;
		text-align: left;
	}

	#app {
		font-family: "PingFang SC", "Microsoft YaHei", "Helvetica Neue", Arial, sans-serif;
		-webkit-font-smoothing: antialiased;
		-moz-osx-font-smoothing: grayscale;
		// text-align: center;
		color: #4A4F4C;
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