export function chooseImage() {
  return new Promise((resolve, reject) => {
    uni.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success(res) {
        resolve(res.tempFilePaths[0])
      },
      fail(err) {
        reject(new Error(err.errMsg || '未选择图片'))
      }
    })
  })
}

export function toast(title) {
  uni.showToast({ title, icon: 'none' })
}

export function nav(url) {
  uni.navigateTo({ url })
}
