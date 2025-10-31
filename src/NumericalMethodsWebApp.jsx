// src/NumericalMethodsWebApp.jsx
import React, { useState } from "react";
import { evaluate, derivative, parse } from "mathjs";
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  Legend,
} from "recharts";

/*
  NumericalMethodsWebApp.jsx (Full)
  - Root finding: Bisection, False Position, Newton, Secant
  - Linear algebra: Gauss Elimination, Gauss-Seidel
  - Interpolation/Extrapolation: Lagrange, Newton's Divided Difference
  - Integration: Trapezoidal, Simpson's 1/3
  - Differentiation: Forward, Backward, Central
  - ODE: Euler, RK4

  Design notes: single-file React functional component.
  Uses mathjs evaluate/derivative for expression handling.
  UI shows appropriate input fields for each method and displays results + chart/table.
*/

export default function NumericalMethodsWebApp() {
  // State (encapsulation)
  const [category, setCategory] = useState("root");
  const [method, setMethod] = useState("bisection"); // specific method inside category
  const [expr, setExpr] = useState("x^3 - x - 2"); // primary function (use x, or use t,y for ODE)
  const [a, setA] = useState("1");
  const [b, setB] = useState("2");
  const [x0, setX0] = useState("1.5");
  const [x1, setX1] = useState("2"); // some methods
  const [tol, setTol] = useState("1e-6");
  const [maxIter, setMaxIter] = useState("50");
  const [extra, setExtra] = useState(""); // extra data: points, n, matrix, h etc.
  const [resultText, setResultText] = useState("");
  const [tableData, setTableData] = useState([]); // for tables/iter history
  const [chartData, setChartData] = useState([]); // for plot (x,y)

  // Helpers
  const parseNumber = (v, fallback = 0) => {
    const n = Number(v);
    return Number.isFinite(n) ? n : fallback;
  };

  const f = (x) => {
    // evaluate expr as function of x
    try {
      return evaluate(expr, { x });
    } catch (e) {
      throw new Error("Invalid function expression for variable x");
    }
  };

  const fODE = (t, y) => {
    // evaluate expr as function of t and y (string should use t and y)
    try {
      return evaluate(expr, { t, y });
    } catch (e) {
      throw new Error("Invalid ODE expression (use variables t and y)");
    }
  };

  // ---------- Root finding methods ----------
  function runBisection() {
    const xl = parseNumber(a);
    const xr = parseNumber(b);
    const tolv = parseNumber(tol, 1e-6);
    const maxI = parseInt(maxIter || "50", 10);
    let left = xl,
      right = xr;
    const rows = [];
    try {
      if (f(left) * f(right) > 0) {
        setResultText("Error: f(a) and f(b) must have opposite signs.");
        return;
      }
    } catch (e) {
      setResultText(e.message);
      return;
    }
    let mid, fm;
    for (let i = 0; i < maxI; i++) {
      mid = (left + right) / 2;
      fm = f(mid);
      rows.push({ iter: i + 1, left, right, mid, fm, error: Math.abs(fm) });
      if (Math.abs(fm) < tolv) break;
      if (f(left) * fm < 0) right = mid;
      else left = mid;
    }
    setTableData(rows);
    setChartData(rows.map((r) => ({ x: r.iter, y: Number(r.mid) })));
    setResultText(`Root ≈ ${mid} (|f(mid)|=${Math.abs(fm)})`);
  }

  function runFalsePosition() {
    const xl = parseNumber(a);
    const xr = parseNumber(b);
    const tolv = parseNumber(tol, 1e-6);
    const maxI = parseInt(maxIter || "50", 10);
    let left = xl,
      right = xr;
    const rows = [];
    try {
      if (f(left) * f(right) > 0) {
        setResultText("Error: f(a) and f(b) must have opposite signs.");
        return;
      }
    } catch (e) {
      setResultText(e.message);
      return;
    }
    let xrNew, fr;
    for (let i = 0; i < maxI; i++) {
      const fl = f(left);
      const frt = f(right);
      xrNew = (left * frt - right * fl) / (frt - fl); // false position formula
      fr = f(xrNew);
      rows.push({ iter: i + 1, left, right, xrNew, fr, error: Math.abs(fr) });
      if (Math.abs(fr) < tolv) break;
      if (fl * fr < 0) right = xrNew;
      else left = xrNew;
    }
    setTableData(rows);
    setChartData(rows.map((r) => ({ x: r.iter, y: Number(r.xrNew) })));
    setResultText(`Root ≈ ${xrNew} (|f|=${Math.abs(fr)})`);
  }

  function runNewton() {
    let x = parseNumber(x0);
    const tolv = parseNumber(tol, 1e-6);
    const maxI = parseInt(maxIter || "50", 10);
    const rows = [];
    try {
      for (let i = 0; i < maxI; i++) {
        const fx = f(x);
        const dfx = derivative(expr, "x").evaluate({ x });
        if (dfx === 0) {
          rows.push({ iter: i + 1, x, fx, dfx, error: "derivative 0" });
          break;
        }
        const x1 = x - fx / dfx;
        const err = Math.abs(x1 - x);
        rows.push({ iter: i + 1, x, fx, dfx, error: err });
        x = x1;
        if (err < tolv) break;
      }
      setTableData(rows);
      setChartData(rows.map((r) => ({ x: r.iter, y: Number(r.x) })));
      setResultText(`Root ≈ ${x}`);
    } catch (e) {
      setResultText(e.message);
    }
  }

  function runSecant() {
    let x_prev = parseNumber(a);
    let x_curr = parseNumber(b);
    const tolv = parseNumber(tol, 1e-6);
    const maxI = parseInt(maxIter || "50", 10);
    const rows = [];
    try {
      for (let i = 0; i < maxI; i++) {
        const fprev = f(x_prev);
        const fcurr = f(x_curr);
        if (fcurr - fprev === 0) {
          rows.push({ iter: i + 1, x_prev, x_curr, error: "denominator 0" });
          break;
        }
        const x_next = x_curr - fcurr * (x_curr - x_prev) / (fcurr - fprev);
        const err = Math.abs(x_next - x_curr);
        rows.push({ iter: i + 1, x_prev, x_curr, x_next, error: err });
        x_prev = x_curr;
        x_curr = x_next;
        if (err < tolv) break;
      }
      setTableData(rows);
      setChartData(rows.map((r) => ({ x: r.iter, y: Number(r.x_next || r.x_curr || r.x1 || 0) })));
      setResultText(`Root ≈ ${x_curr}`);
    } catch (e) {
      setResultText(e.message);
    }
  }

  // ---------- Linear algebra ----------
  // Expect extra to contain matrix rows separated by ; and space or commas between entries
  // Example: "2,1,-1; -3,-1,2; -2,1,2 | 8,-11,-3" (A rows ; B separated by |)
  function parseLinearInput(text) {
    // Accept formats:
    // "a11,a12,a13; a21,a22,a23 | b1,b2,b3"
    // or matrix then RHS newline
    try {
      let [leftPart, rightPart] = text.split("|").map((s) => s && s.trim());
      const Arows = leftPart.split(";").map((r) => r.split(",").map((v) => Number(v.trim())));
      const b = rightPart ? rightPart.split(",").map((v) => Number(v.trim())) : [];
      return { A: Arows, b };
    } catch {
      throw new Error("Invalid matrix input. Use 'a11,a12; a21,a22 | b1,b2' format");
    }
  }

  function gaussEliminationSolve(A, b) {
    // Copy
    const n = A.length;
    const M = A.map((r) => r.slice());
    const bb = b.slice();
    // Forward elimination
    for (let k = 0; k < n; k++) {
      // pivot
      let i_max = k;
      for (let i = k + 1; i < n; i++) {
        if (Math.abs(M[i][k]) > Math.abs(M[i_max][k])) i_max = i;
      }
      if (M[i_max][k] === 0) throw new Error("Matrix is singular or nearly singular");
      // swap rows
      [M[k], M[i_max]] = [M[i_max], M[k]];
      [bb[k], bb[i_max]] = [bb[i_max], bb[k]];
      // elimination
      for (let i = k + 1; i < n; i++) {
        const f = M[i][k] / M[k][k];
        for (let j = k + 1; j < n; j++) M[i][j] -= M[k][j] * f;
        M[i][k] = 0;
        bb[i] -= bb[k] * f;
      }
    }
    // Back substitution
    const x = new Array(n).fill(0);
    for (let i = n - 1; i >= 0; i--) {
      let s = bb[i];
      for (let j = i + 1; j < n; j++) s -= M[i][j] * x[j];
      x[i] = s / M[i][i];
    }
    return x;
  }

  function runGauss() {
    try {
      const { A, b } = parseLinearInput(extra);
      const sol = gaussEliminationSolve(A, b);
      setResultText("Solution: " + sol.map((v, i) => `x${i}=${v.toFixed(6)}`).join(", "));
      // chart: show values
      setChartData(sol.map((v, i) => ({ x: i + 1, y: v })));
      setTableData(sol.map((v, i) => ({ var: `x${i}`, value: v })));
    } catch (e) {
      setResultText(e.message);
    }
  }

  function runGaussSeidel() {
    // Expect extra: iterations(optional) and matrix | rhs same parse as gauss
    try {
      const { A, b } = parseLinearInput(extra);
      const n = A.length;
      const tolv = parseNumber(tol, 1e-6);
      const maxI = parseInt(maxIter || "50", 10);
      let x = new Array(n).fill(0);
      const rows = [];
      for (let iter = 0; iter < maxI; iter++) {
        let maxDiff = 0;
        for (let i = 0; i < n; i++) {
          let sum = 0;
          for (let j = 0; j < n; j++) {
            if (j !== i) sum += A[i][j] * x[j];
          }
          const newXi = (b[i] - sum) / A[i][i];
          maxDiff = Math.max(maxDiff, Math.abs(newXi - x[i]));
          x[i] = newXi;
        }
        rows.push({ iter: iter + 1, x: x.slice() });
        if (maxDiff < tolv) break;
      }
      setResultText("Solution (approx): " + x.map((v, i) => `x${i}=${v.toFixed(6)}`).join(", "));
      setTableData(rows.map((r) => ({ iter: r.iter, x: r.x.join(", ") })));
      setChartData(x.map((v, i) => ({ x: i + 1, y: v })));
    } catch (e) {
      setResultText(e.message);
    }
  }

  // ---------- Interpolation helpers ----------
  function lagrangeInterpolation(points, x) {
    let result = 0;
    for (let i = 0; i < points.length; i++) {
      let term = points[i][1];
      for (let j = 0; j < points.length; j++) {
        if (j !== i) {
          term *= (x - points[j][0]) / (points[i][0] - points[j][0]);
        }
      }
      result += term;
    }
    return result;
  }

  function newtonDividedDifference(points, x) {
    const n = points.length;
    const dd = points.map((p) => [p[1]]);
    for (let j = 1; j < n; j++) {
      for (let i = 0; i < n - j; i++) {
        const num = dd[i + 1][j - 1] - dd[i][j - 1];
        const den = points[i + j][0] - points[i][0];
        dd[i].push(num / den);
      }
    }
    // evaluate polynomial at x
    let result = dd[0][0];
    let mult = 1;
    for (let j = 1; j < n; j++) {
      mult *= (x - points[j - 1][0]);
      result += dd[0][j] * mult;
    }
    return result;
  }

  // ---------- Differentiation ----------
  function runDifferentiation() {
    // extra expected to be step h (e.g., 0.001)
    const h = parseNumber(extra || "0.001", 0.001);
    const xval = parseNumber(a || "0");
    // forward, backward, central
    try {
      const fpx_forward = (f(xval + h) - f(xval)) / h;
      const fpx_backward = (f(xval) - f(xval - h)) / h;
      const fpx_central = (f(xval + h) - f(xval - h)) / (2 * h);
      setResultText(
        `f'(${xval}) ≈ forward:${fpx_forward.toExponential(6)}, backward:${fpx_backward.toExponential(
          6
        )}, central:${fpx_central.toExponential(6)}`
      );
      setTableData([
        { method: "forward", value: fpx_forward },
        { method: "backward", value: fpx_backward },
        { method: "central", value: fpx_central },
      ]);
      setChartData([
        { x: xval - h, y: f(xval - h) },
        { x: xval, y: f(xval) },
        { x: xval + h, y: f(xval + h) },
      ]);
    } catch (e) {
      setResultText(e.message);
    }
  }

  // ---------- ODE solvers ----------
  function runEuler() {
    // extra: t0,tf,h optionally or use a,b,extra as n
    try {
      const t0 = parseNumber(a || "0");
      const tf = parseNumber(b || "1");
      const h = parseNumber(extra || "0.1");
      const n = Math.max(1, Math.ceil((tf - t0) / h));
      const rows = [];
      let t = t0;
      let y = parseNumber(x0 || "0");
      rows.push({ t, y });
      for (let i = 0; i < n; i++) {
        const k1 = fODE(t, y);
        y = y + h * k1;
        t = t + h;
        rows.push({ t, y });
      }
      setResultText(`Final y(${tf}) ≈ ${rows.at(-1).y}`);
      setTableData(rows.map((r) => ({ t: r.t, y: r.y })));
      setChartData(rows.map((r) => ({ x: r.t, y: r.y })));
    } catch (e) {
      setResultText(e.message);
    }
  }

  function runRK4() {
    try {
      const t0 = parseNumber(a || "0");
      const tf = parseNumber(b || "1");
      const h = parseNumber(extra || "0.1");
      const n = Math.max(1, Math.ceil((tf - t0) / h));
      let t = t0;
      let y = parseNumber(x0 || "0");
      const rows = [{ t, y }];
      for (let i = 0; i < n; i++) {
        const k1 = fODE(t, y);
        const k2 = fODE(t + h / 2, y + (h / 2) * k1);
        const k3 = fODE(t + h / 2, y + (h / 2) * k2);
        const k4 = fODE(t + h, y + h * k3);
        y = y + (h / 6) * (k1 + 2 * k2 + 2 * k3 + k4);
        t = t + h;
        rows.push({ t, y });
      }
      setResultText(`Final y(${tf}) ≈ ${rows.at(-1).y}`);
      setTableData(rows.map((r) => ({ t: r.t, y: r.y })));
      setChartData(rows.map((r) => ({ x: r.t, y: r.y })));
    } catch (e) {
      setResultText(e.message);
    }
  }

   // ---------- Integration Trapezoidal ----------
  function runIntegration() {
    const xL = parseNumber(a);
    const xR = parseNumber(b);
    let n = parseInt(extra || "4", 10);
    const h = (xR - xL) / n;
    let s = 0;
    for (let i = 1; i < n; i++) {
      const xi = xL + i * h;
      s += f(xi);
    }
    const integral = (h / 2) * (f(xL) + 2 * s + f(xR));
    setResultText(`Integral (Trapezoidal) ≈ ${integral}`);
    const chartDataLocal = Array.from({ length: n + 1 }, (_, i) => ({
      x: xL + i * h,
      y: f(xL + i * h),
    }));
    setChartData(chartDataLocal);
  }


  // ---------- Dispatcher ----------
  function runAll() {
    setResultText("");
    setTableData([]);
    setChartData([]);
    // route by category+method:
    try {
      if (category === "root") {
        if (method === "bisection") runBisection();
        else if (method === "falseposition") runFalsePosition();
        else if (method === "newton") runNewton();
        else if (method === "secant") runSecant();
      } else if (category === "linear") {
        if (method === "gauss") runGauss();
        else if (method === "seidel") runGaussSeidel();
      } else if (category === "interp") {
        // parse points from extra: "x1,y1; x2,y2; ..."
        const pts = extra.split(";").map((s) => s.trim()).filter(Boolean).map((p) => p.split(",").map((v) => Number(v.trim())));
        if (pts.length < 2) {
          setResultText("Interpolation requires at least 2 points in Extra data (x,y; x,y; ...)");
          return;
        }
        if (method === "lagrange") {
          const xq = parseNumber(a);
          const yq = lagrangeInterpolation(pts, xq);
          setResultText(`f(${xq}) ≈ ${yq}`);
          // chart polynomial approx (sample)
          const xs = [];
          const minx = pts[0][0], maxx = pts.at(-1)[0];
          for (let xi = minx; xi <= maxx; xi += (maxx - minx) / 50 || 0.1) {
            xs.push({ x: xi, y: lagrangeInterpolation(pts, xi) });
          }
          setChartData(xs);
        } else if (method === "newtondiv") {
          const xq = parseNumber(a);
          const yq = newtonDividedDifference(pts, xq);
          setResultText(`f(${xq}) ≈ ${yq}`);
          const xs = [];
          const minx = pts[0][0], maxx = pts.at(-1)[0];
          for (let xi = minx; xi <= maxx; xi += (maxx - minx) / 50 || 0.1) {
            xs.push({ x: xi, y: newtonDividedDifference(pts, xi) });
          }
          setChartData(xs);
        }
      } else if (category === "integration") {
        if (method === "trapezoidal") runIntegration();
        else if (method === "simpson") runSimpson();
      } else if (category === "diff") {
        runDifferentiation();
      } else if (category === "ode") {
        if (method === "euler") runEuler();
        else if (method === "rk4") runRK4();
      }
    } catch (e) {
      setResultText(String(e.message || e));
    }
  }

  // UI helpers
  function renderMethodOptions() {
    if (category === "root") {
      return (
        <>
          <option value="bisection">Bisection</option>
          <option value="falseposition">False Position</option>
          <option value="newton">Newton-Raphson</option>
          <option value="secant">Secant</option>
        </>
      );
    } else if (category === "linear") {
      return (
        <>
          <option value="gauss">Gauss Elimination</option>
          <option value="seidel">Gauss-Seidel</option>
        </>
      );
    } else if (category === "interp") {
      return (
        <>
          <option value="lagrange">Lagrange</option>
          <option value="newtondiv">Newton's Divided Difference</option>
        </>
      );
    } else if (category === "integration") {
      return (
        <>
          <option value="trapezoidal">Trapezoidal</option>
          <option value="simpson">Simpson's 1/3</option>
        </>
      );
    } else if (category === "diff") {
      return (
        <>
          <option value="diff">Numerical Differentiation</option>
        </>
      );
    } else if (category === "ode") {
      return (
        <>
          <option value="euler">Euler</option>
          <option value="rk4">Runge-Kutta 4</option>
        </>
      );
    }
    return null;
  }

  // render
  return (
    <div style={styles.page}>
      <div style={styles.container}>
        <h1 style={styles.title}>Numerical Methods</h1>

        <div style={{ display: "flex", gap: 12, marginBottom: 12 }}>
          <label style={styles.label}>Category:</label>
          <select value={category} onChange={(e) => { setCategory(e.target.value); /* reset method default */ setMethod("bisection"); setResultText(""); setTableData([]); setChartData([]); }}>
            <option value="root">Root of Equation</option>
            <option value="linear">Linear Algebraic Equations</option>
            <option value="interp">Interpolation / Extrapolation</option>
            <option value="integration">Integration</option>
            <option value="diff">Differentiation</option>
            <option value="ode">ODE Solvers</option>
          </select>

          <label style={styles.label}>Method:</label>
          <select value={method} onChange={(e) => { setMethod(e.target.value); setResultText(""); setTableData([]); setChartData([]); }}>
            {renderMethodOptions()}
          </select>
        </div>

        <div style={styles.grid}>
          <div>
            <label style={styles.label}>Primary expression</label>
            <input style={styles.input} value={expr} onChange={(e) => setExpr(e.target.value)} placeholder={category === "ode" ? "Use t and y, e.g. t + y" : "Use x, e.g. x^3 - x - 2"} />
          </div>

          <div>
            <label style={styles.label}>a (or t0 / x query)</label>
            <input style={styles.input} value={a} onChange={(e) => setA(e.target.value)} />
          </div>

          <div>
            <label style={styles.label}>b (or tf / x1)</label>
            <input style={styles.input} value={b} onChange={(e) => setB(e.target.value)} />
          </div>

          <div>
            <label style={styles.label}>x0 (initial guess)</label>
            <input style={styles.input} value={x0} onChange={(e) => setX0(e.target.value)} />
          </div>

          <div>
            <label style={styles.label}>Tolerance</label>
            <input style={styles.input} value={tol} onChange={(e) => setTol(e.target.value)} />
          </div>

          <div>
            <label style={styles.label}>Max Iter</label>
            <input style={styles.input} value={maxIter} onChange={(e) => setMaxIter(e.target.value)} />
          </div>
        </div>

        <div style={{ marginTop: 12 }}>
          <label style={styles.label}>Extra (points, n, matrix|rhs):</label>
          <textarea style={styles.textarea} value={extra} onChange={(e) => setExtra(e.target.value)} placeholder={`Interpolation: "0,0;1,0.84;2,0.91"  | Integration: n=4  | Linear: "a11,a12; a21,a22 | b1,b2"`} />
        </div>

        <div style={{ marginTop: 12 }}>
          <button style={styles.button} onClick={runAll}>Run</button>
          <button style={{ ...styles.button, marginLeft: 8, background: "#444" }} onClick={() => { setResultText(""); setTableData([]); setChartData([]); }}>Clear</button>
        </div>

        <h3 style={{ marginTop: 16 }}>Result</h3>
        <div style={styles.resultBox}>{resultText || "No result yet."}</div>

        {tableData && tableData.length > 0 && (
          <div style={{ marginTop: 12, overflowX: "auto" }}>
            <table style={styles.table}>
              <thead>
                <tr>
                  {Object.keys(tableData[0]).map((k) => (<th key={k} style={styles.th}>{k}</th>))}
                </tr>
              </thead>
              <tbody>
                {tableData.map((row, i) => (
                  <tr key={i}>
                    {Object.values(row).map((v, j) => (<td key={j} style={styles.td}>{typeof v === "number" ? (Number.isFinite(v) ? v.toFixed(6) : String(v)) : (Array.isArray(v) ? v.join(", ") : String(v))}</td>))}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {chartData && chartData.length > 0 && (
          <div style={{ marginTop: 16, height: 320 }}>
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={chartData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="x" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Line type="monotone" dataKey="y" stroke="#2563eb" dot={false} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        )}

        <div style={{ marginTop: 16, color: "#666", fontSize: 13 }}>
          <div>Notes:</div>
          <ul>
            <li>For ODE, set Primary expression using variables <code>t</code> and <code>y</code> (e.g. <code>t + y</code>).</li>
            <li>For Interpolation, Extra must be points like <code>0,0;1,0.84;2,0.9093</code>.</li>
            <li>For Linear algebra, Extra format: matrix rows separated by <code>;</code> and RHS after <code>|</code>. Example: <code>2,1;-1,3 | 5,4</code>.</li>
            <li>Simpson requires even n (Extra). If odd, it will be incremented to even.</li>
          </ul>
        </div>
      </div>
    </div>
  );
}

const styles = {
  page: { fontFamily: "Arial, sans-serif", background: "#f7f7fb", minHeight: "100vh", padding: 20 },
  container: { maxWidth: 1100, margin: "0 auto", background: "#fff", padding: 20, borderRadius: 8, boxShadow: "0 4px 20px rgba(0,0,0,0.06)" },
  title: { margin: 0, marginBottom: 12, fontSize: 22 },
  label: { display: "inline-block", marginRight: 8, fontWeight: 600 },
  grid: { display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", gap: 12, marginTop: 8 },
  input: { width: "100%", padding: 8, borderRadius: 6, border: "1px solid #ddd" },
  textarea: { width: "100%", minHeight: 60, padding: 8, borderRadius: 6, border: "1px solid #ddd", marginTop: 6 },
  button: { padding: "8px 14px", borderRadius: 6, background: "#2563eb", color: "#fff", border: "none", cursor: "pointer" },
  resultBox: { background: "#f3f4f6", padding: 10, borderRadius: 6, minHeight: 40 },
  table: { width: "100%", borderCollapse: "collapse", marginTop: 8 },
  th: { textAlign: "left", padding: 8, borderBottom: "1px solid #eee", background: "#f0f4f8" },
  td: { padding: 8, borderBottom: "1px solid #fafafa" },
};
