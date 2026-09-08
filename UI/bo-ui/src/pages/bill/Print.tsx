function Page() {
  let nativeUrl = window.location.href
  nativeUrl = nativeUrl.replace('/#', '')

  const url = new URL(nativeUrl)
  const urlParams = url.searchParams

  location.href = `http://172.19.208.203:8899/reportApi/api/report/sales?${urlParams}`
  return <></>
}
export default Page
