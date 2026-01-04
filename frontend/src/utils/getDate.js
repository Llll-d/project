//日期时间格式转换功能
function triggeredAtDate(triggeredAt) {
    if (!Array.isArray(triggeredAt) || triggeredAt.length < 6) return '--'
    const newDate = new Date(
        triggeredAt[0],
        triggeredAt[1] - 1,
        triggeredAt[2],
        triggeredAt[3],
        triggeredAt[4],
        triggeredAt[5],
    );

    const date = new Date(newDate);
    const year = date.getFullYear();
    const month = ("0" + (date.getMonth() + 1)).slice(-2); // 月份需要加1且补零到2位
    const day = ("0" + date.getDate()).slice(-2);
    const hour = ("0" + date.getHours()).slice(-2);
    const minute = ("0" + date.getMinutes()).slice(-2);
    const second = ("0" + date.getSeconds()).slice(-2);

    const formattedDate = `${year}-${month}-${day} ${hour}:${minute}:${second}`;
    return formattedDate;
}

export default triggeredAtDate;