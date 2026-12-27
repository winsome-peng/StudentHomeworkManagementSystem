<template>
	<div class="home_wrap">
		<div class="home_card">
			<div class="card_head">
				<div class="card_title">最近作业</div>
				<div class="card_more" @click="moreClick('zuoye')">
					<span>全部作业</span>
					<el-icon><DArrowRight /></el-icon>
				</div>
			</div>
			<div class="home_list">
				<div class="home_row" v-for="(item, index) in zuoyeHomeList" :key="item.id"
					@click="detailClick('zuoye', item.id)">
					<div class="row_index">{{ index + 1 }}</div>
					<div class="row_main">
						<div class="row_title">
							<span class="row_name">{{ item.zuoyemingcheng }}</span>
							<span class="row_state" :class="isEnd(item) ? 'state_end' : 'state_doing'">
								{{ isEnd(item) ? '已截止' : '进行中' }}
							</span>
						</div>
						<div class="row_desc">
							<span>发布：{{ formatDate(item.fabushijian) }}</span>
							<span class="row_gap">·</span>
							<span>截止：{{ formatDate(item.jiezhi) }}</span>
							<template v-if="item.jiaoshixingming">
								<span class="row_gap">·</span>
								<span>{{ item.jiaoshixingming }}</span>
							</template>
						</div>
					</div>
					<el-icon class="row_arrow"><ArrowRight /></el-icon>
				</div>
				<div class="home_empty" v-if="zuoyeHomeList.length === 0">暂无作业</div>
			</div>
		</div>
	</div>
</template>

<script setup>
	import {
		ref,
		getCurrentInstance
	} from 'vue';
	import {
		useRouter
	} from 'vue-router';
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	const router = useRouter()
	//作业首页展示
	const zuoyeHomeList = ref([])
	const getzuoyeHomeList = () => {
		context?.$http({
			url: 'zuoye/list',
			method: 'get',
			params: {
				page: 1,
				limit: 6,
				sort: 'id',
				order: 'desc'
			}
		}).then(res => {
			zuoyeHomeList.value = res.data.data.list
		}).catch(() => {})
	}
	//跳转详情
	const detailClick = (table,id) => {
		router.push(`/index/${table}Detail?id=${id}`)
	}
	const moreClick = (table) => {
		router.push(`/index/${table}List`)
	}
	const formatDate = (val) => {
		if (!val) return '不限'
		return String(val).substring(0, 16)
	}
	const isEnd = (item) => {
		if (!item.jiezhi) return false
		return String(item.jiezhi) < context?.$toolUtil.getCurDateTime()
	}
	const init = () => {
		//作业首页展示
		getzuoyeHomeList()
	}
	init()
</script>

<style lang="scss" scoped>
	.home_wrap {
		padding: 0 10px;
		margin: 0 auto 20px;
		width: 1200px;
	}
	.home_card {
		background: #FAF9F6;
		border: 1px solid #EAE8E1;
		border-radius: 16px;
		overflow: hidden;
		box-shadow: 0 8px 24px rgba(74, 79, 76, .05);
	}
	// 卡片头部
	.card_head {
		padding: 22px 26px 14px;
		display: flex;
		justify-content: space-between;
		align-items: center;
		.card_title {
			position: relative;
			padding-left: 12px;
			color: #4A4F4C;
			font-size: 18px;
			font-weight: 600;
			letter-spacing: .5px;
			line-height: 22px;
			// 左侧灰绿竖条
			&::before {
				content: '';
				position: absolute;
				left: 0;
				top: 3px;
				width: 4px;
				height: 16px;
				border-radius: 2px;
				background: #8B9E92;
			}
		}
		.card_more {
			cursor: pointer;
			display: flex;
			align-items: center;
			gap: 2px;
			color: #8B9E92;
			font-size: 13px;
			transition: color .2s ease;
		}
		.card_more:hover {
			color: #6F8378;
		}
	}
	// 列表
	.home_list {
		padding: 0 12px 12px;
	}
	.home_row {
		cursor: pointer;
		padding: 15px 14px;
		display: flex;
		align-items: center;
		gap: 14px;
		border-top: 1px solid #F1F0EC;
		border-radius: 10px;
		transition: background .2s ease;
		// 序号
		.row_index {
			flex: 0 0 30px;
			width: 30px;
			height: 30px;
			border-radius: 9px;
			background: #EAF0EC;
			color: #6F8378;
			font-size: 13px;
			font-weight: 600;
			display: flex;
			justify-content: center;
			align-items: center;
		}
		.row_main {
			flex: 1;
			min-width: 0;
		}
		// 标题行
		.row_title {
			display: flex;
			align-items: center;
			gap: 8px;
			.row_name {
				color: #4A4F4C;
				font-size: 15px;
				font-weight: 500;
				overflow: hidden;
				white-space: nowrap;
				text-overflow: ellipsis;
			}
			// 状态标签
			.row_state {
				flex: 0 0 auto;
				padding: 0 8px;
				border-radius: 6px;
				font-size: 12px;
				line-height: 20px;
			}
			.state_doing {
				background: #EAF0EC;
				color: #6F8378;
			}
			.state_end {
				background: #F5E7E6;
				color: #B97A75;
			}
		}
		// 副信息行
		.row_desc {
			margin-top: 6px;
			display: flex;
			align-items: center;
			flex-wrap: wrap;
			color: #7A827D;
			font-size: 13px;
			.row_gap {
				margin: 0 6px;
				color: #C3D0C7;
			}
		}
		// 箭头
		.row_arrow {
			flex: 0 0 auto;
			color: #C3D0C7;
			font-size: 16px;
			transition: color .2s ease;
		}
	}
	.home_row:first-child {
		border-top: 0;
	}
	.home_row:hover {
		background: #F3F6F3;
	}
	.home_row:hover .row_arrow {
		color: #8B9E92;
	}
	// 空状态
	.home_empty {
		padding: 46px 0;
		color: #A5ABA7;
		font-size: 14px;
		text-align: center;
	}
</style>
