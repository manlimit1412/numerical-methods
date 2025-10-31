function calculate() {
  const exprString = document.getElementById('expr').value;
  const x = parseFloat(document.getElementById('x').value);
  let result;

  try {
    // ใช้ math.js เพื่อคำนวณ
    const expr = math.compile(exprString);
    result = expr.evaluate({ x: x });
  } catch (err) {
    result = 'สมการไม่ถูกต้อง';
  }

  document.getElementById('result').innerText = 'ผลลัพธ์: ' + result;
}
