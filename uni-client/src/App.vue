<template>
  <slot />
</template>

<style>
page {
  min-height: 100%;
  background: #f7f3ea;
  color: #26352b;
  font-family: "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
}

.page {
  min-height: 100vh;
  box-sizing: border-box;
  padding: 28rpx;
}

.shell {
  width: 100%;
  max-width: 1120px;
  margin: 0 auto;
}

.panel {
  background: #fffaf1;
  border: 1px solid #eadfc9;
  border-radius: 8px;
  box-shadow: 0 12px 30px rgba(51, 64, 44, 0.08);
}

.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 76rpx;
  padding: 0 28rpx;
  border-radius: 8px;
  background: #2f8b57;
  color: #fff;
  font-size: 28rpx;
}

.btn.ghost {
  background: #fffaf1;
  color: #2f8b57;
  border: 1px solid #9ac8a8;
}

.input {
  box-sizing: border-box;
  width: 100%;
  min-height: 76rpx;
  padding: 0 22rpx;
  border: 1px solid #ddcfb7;
  border-radius: 8px;
  background: #fff;
  color: #26352b;
}

.muted {
  color: #7c826f;
}

@media screen and (min-width: 768px) {
  .page {
    padding: 32px;
  }
}
</style>
