class NumericalSolver {
  static bisection(expr, a, b, tol = 1e-8, maxIter = 100) {
    let fa = expr.f(a), fb = expr.f(b);
    if (fa * fb > 0) throw new Error("ฟังก์ชันมีค่าเดียวกันทั้งสองข้าง");

    let mid, fm;
    for (let i = 0; i < maxIter; i++) {
      mid = (a + b) / 2;
      fm = expr.f(mid);
      if (Math.abs(fm) < tol) break;
      if (fa * fm < 0) { b = mid; fb = fm; } else { a = mid; fa = fm; }
    }
    return { root: mid, fRoot: fm };
  }
}

module.exports = NumericalSolver;
