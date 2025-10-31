// ใช้คลาส OOP สำหรับการคำนวณฟังก์ชัน
class Expression {
  constructor(exprString) {
    this.exprString = exprString;
    this.f = math.compile(exprString); // ใช้ math.js (โหลดเพิ่มได้)
  }

  eval(x) {
    return this.f.evaluate({ x });
  }
}

document.getElementById('calculateBtn').addEventListener('click', async () => {
  const func = document.getElementById('functionInput').value;
  const expr = new Expression(func);

  // วาดกราฟ
  const xs = [];
  const ys = [];
  for (let x = -10; x <= 10; x += 0.1) {
    xs.push(x);
    ys.push(expr.eval(x));
  }

  Plotly.newPlot('plot', [{
    x: xs, y: ys, mode: 'lines', name: 'f(x)'
  }]);

  // ส่งไป backend เพื่อคำนวณ
  const res = await fetch('http://localhost:4000/api/compute/root', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      exprString: func,
      method: 'bisection',
      params: { a: -10, b: 10, tol: 1e-6 }
    })
  });
  const data = await res.json();
  document.getElementById('result').innerText = JSON.stringify(data, null, 2);
});
