const Expression = require('../lib/Expression');
const NumericalSolver = require('../lib/NumericalSolver');

async function computeRoot(req, res) {
  try {
    const { exprString, method, params } = req.body;
    const expr = new Expression(exprString);

    const result = NumericalSolver.bisection(expr, params.a, params.b, params.tol);
    res.json({ ok: true, result });
  } catch (err) {
    res.status(400).json({ ok: false, error: err.message });
  }
}

module.exports = { computeRoot };
