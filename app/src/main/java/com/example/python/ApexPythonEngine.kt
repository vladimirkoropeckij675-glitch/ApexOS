package com.example.python

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class PythonRunResult(
    val output: String,
    val error: String? = null,
    val elapsedMs: Long = 0L
)

/**
 * Pure-Kotlin Python 3 subset interpreter for ApexOS.
 * Supports variables, arithmetic, f-strings, lists, dicts, list comprehensions,
 * if/elif/else, for/while loops, def functions with recursion, math & random modules.
 */
class ApexPythonEngine {

    private class ReturnSignal(val value: Any?) : RuntimeException()
    private class BreakSignal : RuntimeException()
    private class ContinueSignal : RuntimeException()
    private class PyError(message: String) : RuntimeException(message)

    private data class PyFunction(
        val name: String,
        val params: List<String>,
        val body: List<LineNode>
    )

    private data class LineNode(
        val lineNumber: Int,
        val indent: Int,
        val code: String
    )

    private val stdout = StringBuilder()
    private var stepCount = 0
    private val maxSteps = 20_000
    private val globals = linkedMapOf<String, Any?>()
    private val functions = linkedMapOf<String, PyFunction>()
    private val importedModules = mutableSetOf<String>()

    fun execute(source: String, resetState: Boolean = true): PythonRunResult {
        val start = System.currentTimeMillis()
        stdout.clear()
        stepCount = 0
        if (resetState) {
            globals.clear()
            functions.clear()
            importedModules.clear()
        }

        return try {
            val lines = parseLines(source)
            execBlock(lines, 0, lines.size, globals)
            PythonRunResult(
                output = stdout.toString().trimEnd('\n'),
                error = null,
                elapsedMs = (System.currentTimeMillis() - start).coerceAtLeast(1L)
            )
        } catch (e: PyError) {
            PythonRunResult(
                output = stdout.toString().trimEnd('\n'),
                error = e.message,
                elapsedMs = (System.currentTimeMillis() - start).coerceAtLeast(1L)
            )
        } catch (e: Exception) {
            PythonRunResult(
                output = stdout.toString().trimEnd('\n'),
                error = "RuntimeError: ${e.message ?: "Execution failed"}",
                elapsedMs = (System.currentTimeMillis() - start).coerceAtLeast(1L)
            )
        }
    }

    private fun parseLines(source: String): List<LineNode> {
        val result = mutableListOf<LineNode>()
        source.replace("\r\n", "\n").split("\n").forEachIndexed { idx, raw ->
            val strippedComment = stripComment(raw)
            if (strippedComment.isBlank()) return@forEachIndexed
            val expanded = strippedComment.replace("\t", "    ")
            val indent = expanded.takeWhile { it == ' ' }.length
            result.add(LineNode(idx + 1, indent, expanded.trim()))
        }
        return result
    }

    private fun stripComment(line: String): String {
        var inSingle = false
        var inDouble = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '\\' && (inSingle || inDouble)) {
                i += 2
                continue
            }
            if (c == '\'' && !inDouble) inSingle = !inSingle
            else if (c == '"' && !inSingle) inDouble = !inDouble
            else if (c == '#' && !inSingle && !inDouble) return line.substring(0, i)
            i++
        }
        return line
    }

    private fun findBlockEnd(lines: List<LineNode>, startIdx: Int, parentIndent: Int): Int {
        var i = startIdx
        while (i < lines.size && lines[i].indent > parentIndent) {
            i++
        }
        return i
    }

    private fun tick(lineNum: Int) {
        if (++stepCount > maxSteps) {
            throw PyError("Line $lineNum: TimeoutError: Loop exceeded $maxSteps steps")
        }
    }

    private fun execBlock(
        lines: List<LineNode>,
        from: Int,
        to: Int,
        env: MutableMap<String, Any?>
    ) {
        var i = from
        while (i < to) {
            val node = lines[i]
            tick(node.lineNumber)
            val code = node.code

            when {
                code == "pass" -> i++
                code == "break" -> throw BreakSignal()
                code == "continue" -> throw ContinueSignal()
                code.startsWith("import ") -> {
                    code.removePrefix("import ").split(",").forEach {
                        importedModules.add(it.trim())
                    }
                    i++
                }
                code.startsWith("return") && (code == "return" || code.startsWith("return ")) -> {
                    val expr = code.removePrefix("return").trim()
                    val v = if (expr.isEmpty()) null else evalExpr(expr, env, node.lineNumber)
                    throw ReturnSignal(v)
                }
                code.startsWith("def ") && code.endsWith(":") -> {
                    val header = code.removePrefix("def ").removeSuffix(":").trim()
                    val lp = header.indexOf('(')
                    val rp = header.lastIndexOf(')')
                    if (lp < 0 || rp < lp) throw PyError("Line ${node.lineNumber}: SyntaxError in def")
                    val name = header.substring(0, lp).trim()
                    val paramsStr = header.substring(lp + 1, rp).trim()
                    val params = if (paramsStr.isEmpty()) emptyList() else paramsStr.split(",").map { it.trim() }
                    val blockEnd = findBlockEnd(lines, i + 1, node.indent)
                    functions[name] = PyFunction(name, params, lines.subList(i + 1, blockEnd))
                    i = blockEnd
                }
                code.startsWith("if ") && code.endsWith(":") -> {
                    var cursor = i
                    var executed = false
                    while (cursor < to) {
                        val curNode = lines[cursor]
                        if (curNode.indent != node.indent) break
                        val curCode = curNode.code
                        val isIf = cursor == i && curCode.startsWith("if ") && curCode.endsWith(":")
                        val isElif = cursor > i && curCode.startsWith("elif ") && curCode.endsWith(":")
                        val isElse = cursor > i && curCode == "else:"
                        if (!isIf && !isElif && !isElse) break

                        val branchEnd = findBlockEnd(lines, cursor + 1, curNode.indent)
                        if (!executed) {
                            val condOk = when {
                                isElse -> true
                                isIf -> isTruthy(evalExpr(curCode.removePrefix("if ").removeSuffix(":").trim(), env, curNode.lineNumber))
                                else -> isTruthy(evalExpr(curCode.removePrefix("elif ").removeSuffix(":").trim(), env, curNode.lineNumber))
                            }
                            if (condOk) {
                                execBlock(lines, cursor + 1, branchEnd, env)
                                executed = true
                            }
                        }
                        cursor = branchEnd
                        if (isElse) break
                    }
                    i = cursor
                }
                code.startsWith("while ") && code.endsWith(":") -> {
                    val condExpr = code.removePrefix("while ").removeSuffix(":").trim()
                    val blockEnd = findBlockEnd(lines, i + 1, node.indent)
                    while (isTruthy(evalExpr(condExpr, env, node.lineNumber))) {
                        tick(node.lineNumber)
                        try {
                            execBlock(lines, i + 1, blockEnd, env)
                        } catch (_: ContinueSignal) {
                            continue
                        } catch (_: BreakSignal) {
                            break
                        }
                    }
                    i = blockEnd
                }
                code.startsWith("for ") && code.endsWith(":") -> {
                    val header = code.removePrefix("for ").removeSuffix(":").trim()
                    val inIdx = findTopLevelKeyword(header, "in")
                    if (inIdx < 0) throw PyError("Line ${node.lineNumber}: SyntaxError in for loop")
                    val targetVar = header.substring(0, inIdx).trim()
                    val iterExpr = header.substring(inIdx + 2).trim()
                    val iterable = toList(evalExpr(iterExpr, env, node.lineNumber), node.lineNumber)
                    val blockEnd = findBlockEnd(lines, i + 1, node.indent)
                    for (item in iterable) {
                        tick(node.lineNumber)
                        assignTarget(targetVar, item, env, node.lineNumber)
                        try {
                            execBlock(lines, i + 1, blockEnd, env)
                        } catch (_: ContinueSignal) {
                            continue
                        } catch (_: BreakSignal) {
                            break
                        }
                    }
                    i = blockEnd
                }
                else -> {
                    execSimpleStatement(code, env, node.lineNumber)
                    i++
                }
            }
        }
    }

    private fun execSimpleStatement(code: String, env: MutableMap<String, Any?>, lineNum: Int) {
        // Compound assignments (+=, -=, *=, /=)
        for (op in listOf("+=", "-=", "*=", "/=")) {
            val idx = findTopLevelToken(code, op)
            if (idx > 0) {
                val lhs = code.substring(0, idx).trim()
                val rhs = evalExpr(code.substring(idx + op.length).trim(), env, lineNum)
                val cur = evalExpr(lhs, env, lineNum)
                val nextVal = applyBinaryOp(cur, rhs, op.first().toString(), lineNum)
                assignTarget(lhs, nextVal, env, lineNum)
                return
            }
        }

        // Standard assignment (=)
        val eqIdx = findAssignmentEquals(code)
        if (eqIdx > 0) {
            val lhs = code.substring(0, eqIdx).trim()
            val rhsExpr = code.substring(eqIdx + 1).trim()
            val rhsParts = splitTopLevel(rhsExpr, ',')
            if (rhsParts.size > 1 && splitTopLevel(lhs, ',').size == rhsParts.size) {
                val values = rhsParts.map { evalExpr(it.trim(), env, lineNum) }
                splitTopLevel(lhs, ',').forEachIndexed { idx, target ->
                    assignTarget(target.trim(), values[idx], env, lineNum)
                }
            } else {
                val value = evalExpr(rhsExpr, env, lineNum)
                assignTarget(lhs, value, env, lineNum)
            }
            return
        }

        // Bare expression (e.g. function call or REPL expression)
        val value = evalExpr(code, env, lineNum)
        if (value != null && !code.startsWith("print(") && !code.contains(".append(")) {
            // Only suppress side-effecting void calls; keep explicit print output clean
        }
    }

    private fun assignTarget(lhs: String, value: Any?, env: MutableMap<String, Any?>, lineNum: Int) {
        val targets = splitTopLevel(lhs, ',')
        if (targets.size > 1) {
            val list = toList(value, lineNum)
            if (list.size != targets.size) throw PyError("Line $lineNum: ValueError unpacking")
            targets.forEachIndexed { idx, t -> assignTarget(t.trim(), list[idx], env, lineNum) }
            return
        }
        val bracketIdx = lhs.indexOf('[')
        if (bracketIdx > 0 && lhs.endsWith("]")) {
            val container = evalExpr(lhs.substring(0, bracketIdx).trim(), env, lineNum)
            val key = evalExpr(lhs.substring(bracketIdx + 1, lhs.length - 1).trim(), env, lineNum)
            when (container) {
                is MutableList<*> -> {
                    @Suppress("UNCHECKED_CAST")
                    val list = container as MutableList<Any?>
                    val idx = toInt(key, lineNum)
                    val realIdx = if (idx < 0) list.size + idx else idx
                    if (realIdx !in list.indices) throw PyError("Line $lineNum: IndexError")
                    list[realIdx] = value
                }
                is MutableMap<*, *> -> {
                    @Suppress("UNCHECKED_CAST")
                    (container as MutableMap<Any?, Any?>)[key] = value
                }
                else -> throw PyError("Line $lineNum: TypeError item assignment")
            }
            return
        }
        env[lhs] = value
    }

    fun evalInteractive(expression: String): PythonRunResult {
        val start = System.currentTimeMillis()
        stdout.clear()
        stepCount = 0
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) return PythonRunResult("")
        return try {
            val isStmt = trimmed.startsWith("for ") || trimmed.startsWith("if ") ||
                trimmed.startsWith("while ") || trimmed.startsWith("def ") ||
                trimmed.startsWith("import ") || findAssignmentEquals(trimmed) > 0 ||
                listOf("+=", "-=", "*=", "/=").any { findTopLevelToken(trimmed, it) > 0 }
            if (isStmt) {
                val lines = parseLines(trimmed)
                execBlock(lines, 0, lines.size, globals)
                PythonRunResult(stdout.toString().trimEnd('\n'), null, (System.currentTimeMillis() - start).coerceAtLeast(1L))
            } else {
                val v = evalExpr(trimmed, globals, 1)
                val printed = stdout.toString().trimEnd('\n')
                val out = when {
                    printed.isNotEmpty() -> printed
                    v != null -> formatPythonValue(v)
                    else -> ""
                }
                PythonRunResult(out, null, (System.currentTimeMillis() - start).coerceAtLeast(1L))
            }
        } catch (e: Exception) {
            PythonRunResult(stdout.toString().trimEnd('\n'), e.message ?: "Error", (System.currentTimeMillis() - start).coerceAtLeast(1L))
        }
    }

    private fun evalExpr(raw: String, env: MutableMap<String, Any?>, lineNum: Int): Any? {
        val expr = raw.trim()
        if (expr.isEmpty()) return null

        // Strip enclosing parentheses
        if (expr.startsWith("(") && expr.endsWith(")") && matchingClose(expr, 0) == expr.lastIndex) {
            val inner = expr.substring(1, expr.length - 1).trim()
            val tupleParts = splitTopLevel(inner, ',')
            return if (tupleParts.size > 1) {
                tupleParts.map { evalExpr(it, env, lineNum) }.toMutableList()
            } else {
                evalExpr(inner, env, lineNum)
            }
        }

        // Boolean OR / AND
        findTopLevelKeyword(expr, "or").let { idx ->
            if (idx > 0) {
                val left = evalExpr(expr.substring(0, idx), env, lineNum)
                return if (isTruthy(left)) left else evalExpr(expr.substring(idx + 2), env, lineNum)
            }
        }
        findTopLevelKeyword(expr, "and").let { idx ->
            if (idx > 0) {
                val left = evalExpr(expr.substring(0, idx), env, lineNum)
                return if (!isTruthy(left)) left else evalExpr(expr.substring(idx + 3), env, lineNum)
            }
        }
        if (expr.startsWith("not ")) {
            return !isTruthy(evalExpr(expr.removePrefix("not "), env, lineNum))
        }

        // Comparisons
        for (op in listOf("==", "!=", "<=", ">=", "<", ">")) {
            val idx = findTopLevelComparison(expr, op)
            if (idx > 0) {
                val l = evalExpr(expr.substring(0, idx), env, lineNum)
                val r = evalExpr(expr.substring(idx + op.length), env, lineNum)
                return compareValues(l, r, op, lineNum)
            }
        }
        findTopLevelKeyword(expr, "in").let { idx ->
            if (idx > 0) {
                val needle = evalExpr(expr.substring(0, idx), env, lineNum)
                val hay = evalExpr(expr.substring(idx + 2), env, lineNum)
                return when (hay) {
                    is String -> hay.contains(formatPythonValue(needle))
                    is Collection<*> -> hay.contains(needle)
                    is Map<*, *> -> hay.containsKey(needle)
                    else -> false
                }
            }
        }

        // Addition / Subtraction (rightmost top-level)
        findRightmostAddSub(expr)?.let { (idx, op) ->
            val l = evalExpr(expr.substring(0, idx), env, lineNum)
            val r = evalExpr(expr.substring(idx + 1), env, lineNum)
            return applyBinaryOp(l, r, op, lineNum)
        }

        // Multiplication / Division / Modulo
        findRightmostMulDiv(expr)?.let { (idx, op) ->
            val l = evalExpr(expr.substring(0, idx), env, lineNum)
            val r = evalExpr(expr.substring(idx + op.length), env, lineNum)
            return applyBinaryOp(l, r, op, lineNum)
        }

        // Unary minus / plus
        if (expr.startsWith("-")) {
            val v = evalExpr(expr.substring(1), env, lineNum)
            return when (v) {
                is Long -> -v
                is Double -> -v
                else -> throw PyError("Line $lineNum: Bad unary -")
            }
        }
        if (expr.startsWith("+")) {
            return evalExpr(expr.substring(1), env, lineNum)
        }

        // Exponentiation (**)
        val powIdx = findTopLevelToken(expr, "**")
        if (powIdx > 0) {
            val l = evalExpr(expr.substring(0, powIdx), env, lineNum)
            val r = evalExpr(expr.substring(powIdx + 2), env, lineNum)
            return applyBinaryOp(l, r, "**", lineNum)
        }

        // Literals
        if (expr == "True") return true
        if (expr == "False") return false
        if (expr == "None") return null

        // f-string
        if ((expr.startsWith("f\"") && expr.endsWith("\"")) || (expr.startsWith("f'") && expr.endsWith("'"))) {
            return evalFString(expr.substring(2, expr.length - 1), env, lineNum)
        }
        // Regular string
        if ((expr.startsWith("\"") && expr.endsWith("\"")) || (expr.startsWith("'") && expr.endsWith("'"))) {
            return unescapeString(expr.substring(1, expr.length - 1))
        }

        // Numbers
        expr.toLongOrNull()?.let { return it }
        expr.toDoubleOrNull()?.let { return it }

        // List literal or list comprehension
        if (expr.startsWith("[") && expr.endsWith("]") && matchingClose(expr, 0) == expr.lastIndex) {
            val inner = expr.substring(1, expr.length - 1).trim()
            if (inner.isEmpty()) return mutableListOf<Any?>()
            val forIdx = findTopLevelKeyword(inner, "for")
            if (forIdx > 0) {
                return evalListComp(inner, forIdx, env, lineNum)
            }
            return splitTopLevel(inner, ',').map { evalExpr(it, env, lineNum) }.toMutableList()
        }

        // Dict literal
        if (expr.startsWith("{") && expr.endsWith("}") && matchingClose(expr, 0) == expr.lastIndex) {
            val inner = expr.substring(1, expr.length - 1).trim()
            val map = linkedMapOf<Any?, Any?>()
            if (inner.isNotEmpty()) {
                splitTopLevel(inner, ',').forEach { pair ->
                    val colonIdx = findTopLevelToken(pair, ":")
                    if (colonIdx < 0) throw PyError("Line $lineNum: Invalid dict entry")
                    val k = evalExpr(pair.substring(0, colonIdx), env, lineNum)
                    val v = evalExpr(pair.substring(colonIdx + 1), env, lineNum)
                    map[k] = v
                }
            }
            return map
        }

        // Indexing: target[idx]
        if (expr.endsWith("]")) {
            val openIdx = findMatchingOpen(expr, expr.lastIndex)
            if (openIdx > 0) {
                val target = evalExpr(expr.substring(0, openIdx), env, lineNum)
                val indexRaw = expr.substring(openIdx + 1, expr.lastIndex).trim()
                val sliceColon = findTopLevelToken(indexRaw, ":")
                if (sliceColon >= 0) {
                    val startPart = indexRaw.substring(0, sliceColon).trim()
                    val endPart = indexRaw.substring(sliceColon + 1).trim()
                    return applySlice(target, startPart, endPart, env, lineNum)
                }
                val key = evalExpr(indexRaw, env, lineNum)
                return when (target) {
                    is List<*> -> {
                        val idx = toInt(key, lineNum)
                        val real = if (idx < 0) target.size + idx else idx
                        target.getOrElse(real) { throw PyError("Line $lineNum: IndexError") }
                    }
                    is String -> {
                        val idx = toInt(key, lineNum)
                        val real = if (idx < 0) target.length + idx else idx
                        if (real !in target.indices) throw PyError("Line $lineNum: IndexError")
                        target[real].toString()
                    }
                    is Map<*, *> -> target[key]
                    else -> throw PyError("Line $lineNum: Object not subscriptable")
                }
            }
        }

        // Function / Method call: target(args)
        if (expr.endsWith(")")) {
            val openIdx = findMatchingOpen(expr, expr.lastIndex)
            if (openIdx > 0) {
                val callee = expr.substring(0, openIdx).trim()
                val argsRaw = expr.substring(openIdx + 1, expr.lastIndex).trim()
                val args = if (argsRaw.isEmpty()) emptyList() else splitTopLevel(argsRaw, ',').map { evalExpr(it, env, lineNum) }
                return invokeCall(callee, args, env, lineNum)
            }
        }

        // Attribute access (e.g. math.pi)
        val dotIdx = findLastTopLevelDot(expr)
        if (dotIdx > 0) {
            val objName = expr.substring(0, dotIdx).trim()
            val attr = expr.substring(dotIdx + 1).trim()
            if (objName == "math" && attr == "pi") return PI
            if (objName == "math" && attr == "e") return kotlin.math.E
        }

        // Variable lookup
        if (env.containsKey(expr)) return env[expr]
        if (globals.containsKey(expr)) return globals[expr]
        throw PyError("Line $lineNum: NameError: name '$expr' is not defined")
    }

    private fun evalListComp(inner: String, forIdx: Int, env: MutableMap<String, Any?>, lineNum: Int): MutableList<Any?> {
        val bodyExpr = inner.substring(0, forIdx).trim()
        val afterFor = inner.substring(forIdx + 3).trim()
        val inIdx = findTopLevelKeyword(afterFor, "in")
        if (inIdx < 0) throw PyError("Line $lineNum: Invalid list comprehension")
        val varName = afterFor.substring(0, inIdx).trim()
        val rest = afterFor.substring(inIdx + 2).trim()
        val ifIdx = findTopLevelKeyword(rest, "if")
        val iterExpr = if (ifIdx > 0) rest.substring(0, ifIdx).trim() else rest
        val condExpr = if (ifIdx > 0) rest.substring(ifIdx + 2).trim() else null

        val items = toList(evalExpr(iterExpr, env, lineNum), lineNum)
        val out = mutableListOf<Any?>()
        val localEnv = LinkedHashMap(env)
        for (item in items) {
            tick(lineNum)
            localEnv[varName] = item
            if (condExpr == null || isTruthy(evalExpr(condExpr, localEnv, lineNum))) {
                out.add(evalExpr(bodyExpr, localEnv, lineNum))
            }
        }
        return out
    }

    private fun evalFString(template: String, env: MutableMap<String, Any?>, lineNum: Int): String {
        val sb = StringBuilder()
        var i = 0
        while (i < template.length) {
            val c = template[i]
            if (c == '{') {
                val close = template.indexOf('}', i + 1)
                if (close > i) {
                    val inner = template.substring(i + 1, close)
                    sb.append(formatPythonValue(evalExpr(inner, env, lineNum)))
                    i = close + 1
                    continue
                }
            }
            sb.append(c)
            i++
        }
        return unescapeString(sb.toString())
    }

    private fun unescapeString(s: String): String =
        s.replace("\\n", "\n").replace("\\t", "\t").replace("\\\"", "\"").replace("\\'", "'")

    private fun invokeCall(callee: String, args: List<Any?>, env: MutableMap<String, Any?>, lineNum: Int): Any? {
        val dotIdx = findLastTopLevelDot(callee)
        if (dotIdx > 0) {
            val receiverExpr = callee.substring(0, dotIdx).trim()
            val method = callee.substring(dotIdx + 1).trim()
            // Modules
            if (receiverExpr == "math") return invokeMath(method, args, lineNum)
            if (receiverExpr == "random") return invokeRandom(method, args, lineNum)
            val receiver = evalExpr(receiverExpr, env, lineNum)
            return invokeMethod(receiver, method, args, lineNum)
        }

        // User-defined function
        functions[callee]?.let { fn ->
            val localEnv = LinkedHashMap<String, Any?>()
            fn.params.forEachIndexed { idx, param ->
                localEnv[param] = args.getOrNull(idx)
            }
            return try {
                execBlock(fn.body, 0, fn.body.size, localEnv)
                null
            } catch (ret: ReturnSignal) {
                ret.value
            }
        }

        // Built-in functions
        return when (callee) {
            "print" -> {
                stdout.append(args.joinToString(" ") { formatPythonValue(it) }).append('\n')
                null
            }
            "len" -> when (val x = args.firstOrNull()) {
                is String -> x.length.toLong()
                is Collection<*> -> x.size.toLong()
                is Map<*, *> -> x.size.toLong()
                else -> throw PyError("Line $lineNum: TypeError in len()")
            }
            "range" -> {
                val (start, stop, step) = when (args.size) {
                    1 -> Triple(0L, toLong(args[0], lineNum), 1L)
                    2 -> Triple(toLong(args[0], lineNum), toLong(args[1], lineNum), 1L)
                    3 -> Triple(toLong(args[0], lineNum), toLong(args[1], lineNum), toLong(args[2], lineNum))
                    else -> throw PyError("Line $lineNum: range() takes 1-3 arguments")
                }
                if (step == 0L) throw PyError("Line $lineNum: range() step cannot be 0")
                val list = mutableListOf<Any?>()
                var cur = start
                while ((step > 0 && cur < stop) || (step < 0 && cur > stop)) {
                    if (list.size > 5000) throw PyError("Line $lineNum: range() too large")
                    list.add(cur)
                    cur += step
                }
                list
            }
            "int" -> toLong(args.firstOrNull(), lineNum)
            "float" -> toDouble(args.firstOrNull(), lineNum)
            "str" -> formatPythonValue(args.firstOrNull())
            "bool" -> isTruthy(args.firstOrNull())
            "abs" -> when (val v = args.firstOrNull()) {
                is Long -> abs(v)
                is Double -> abs(v)
                else -> throw PyError("Line $lineNum: abs() expects number")
            }
            "round" -> {
                val v = toDouble(args.firstOrNull(), lineNum)
                if (args.size >= 2) {
                    val digits = toInt(args[1], lineNum)
                    val factor = 10.0.pow(digits)
                    round(v * factor) / factor
                } else {
                    round(v).toLong()
                }
            }
            "sum" -> {
                val list = toList(args.firstOrNull(), lineNum)
                if (list.any { it is Double }) list.sumOf { toDouble(it, lineNum) }
                else list.sumOf { toLong(it, lineNum) }
            }
            "min" -> {
                val items = if (args.size == 1 && args[0] is List<*>) toList(args[0], lineNum) else args
                items.minByOrNull { toDouble(it, lineNum) }
            }
            "max" -> {
                val items = if (args.size == 1 && args[0] is List<*>) toList(args[0], lineNum) else args
                items.maxByOrNull { toDouble(it, lineNum) }
            }
            "sorted" -> toList(args.firstOrNull(), lineNum).sortedBy { toDoubleOrString(it) }.toMutableList()
            "reversed" -> toList(args.firstOrNull(), lineNum).reversed().toMutableList()
            "list" -> if (args.isEmpty()) mutableListOf<Any?>() else toList(args[0], lineNum).toMutableList()
            "type" -> when (args.firstOrNull()) {
                is Long -> "<class 'int'>"
                is Double -> "<class 'float'>"
                is String -> "<class 'str'>"
                is Boolean -> "<class 'bool'>"
                is List<*> -> "<class 'list'>"
                is Map<*, *> -> "<class 'dict'>"
                null -> "<class 'NoneType'>"
                else -> "<class 'object'>"
            }
            else -> throw PyError("Line $lineNum: NameError: '$callee' is not defined")
        }
    }

    private fun invokeMath(method: String, args: List<Any?>, lineNum: Int): Any {
        return when (method) {
            "sqrt" -> sqrt(toDouble(args.firstOrNull(), lineNum))
            "sin" -> sin(toDouble(args.firstOrNull(), lineNum))
            "cos" -> cos(toDouble(args.firstOrNull(), lineNum))
            "floor" -> floor(toDouble(args.firstOrNull(), lineNum)).toLong()
            "ceil" -> ceil(toDouble(args.firstOrNull(), lineNum)).toLong()
            "pow" -> toDouble(args.getOrNull(0), lineNum).pow(toDouble(args.getOrNull(1), lineNum))
            else -> throw PyError("Line $lineNum: AttributeError: math.$method")
        }
    }

    private fun invokeRandom(method: String, args: List<Any?>, lineNum: Int): Any? {
        return when (method) {
            "randint" -> {
                val a = toInt(args.getOrNull(0), lineNum)
                val b = toInt(args.getOrNull(1), lineNum)
                Random.nextInt(a, b + 1).toLong()
            }
            "random" -> Random.nextDouble()
            "choice" -> {
                val items = toList(args.firstOrNull(), lineNum)
                if (items.isEmpty()) throw PyError("Line $lineNum: IndexError: empty sequence")
                items[Random.nextInt(items.size)]
            }
            else -> throw PyError("Line $lineNum: AttributeError: random.$method")
        }
    }

    private fun invokeMethod(receiver: Any?, method: String, args: List<Any?>, lineNum: Int): Any? {
        return when (receiver) {
            is MutableList<*> -> {
                @Suppress("UNCHECKED_CAST")
                val list = receiver as MutableList<Any?>
                when (method) {
                    "append" -> { list.add(args.firstOrNull()); null }
                    "pop" -> if (list.isEmpty()) throw PyError("Line $lineNum: pop from empty list") else list.removeAt(list.lastIndex)
                    "clear" -> { list.clear(); null }
                    "reverse" -> { list.reverse(); null }
                    else -> throw PyError("Line $lineNum: AttributeError: list.$method")
                }
            }
            is String -> when (method) {
                "upper" -> receiver.uppercase()
                "lower" -> receiver.lowercase()
                "strip" -> receiver.trim()
                "split" -> {
                    val sep = args.firstOrNull()?.toString()
                    (if (sep == null) receiver.trim().split(Regex("\\s+")) else receiver.split(sep)).toMutableList()
                }
                "join" -> toList(args.firstOrNull(), lineNum).joinToString(receiver) { formatPythonValue(it) }
                "replace" -> receiver.replace(args.getOrNull(0)?.toString() ?: "", args.getOrNull(1)?.toString() ?: "")
                else -> throw PyError("Line $lineNum: AttributeError: str.$method")
            }
            is Map<*, *> -> when (method) {
                "keys" -> receiver.keys.toMutableList()
                "values" -> receiver.values.toMutableList()
                "get" -> receiver[args.getOrNull(0)] ?: args.getOrNull(1)
                else -> throw PyError("Line $lineNum: AttributeError: dict.$method")
            }
            else -> throw PyError("Line $lineNum: AttributeError: '$method'")
        }
    }

    private fun applySlice(target: Any?, startPart: String, endPart: String, env: MutableMap<String, Any?>, lineNum: Int): Any {
        val size = when (target) {
            is List<*> -> target.size
            is String -> target.length
            else -> throw PyError("Line $lineNum: Cannot slice object")
        }
        val rawStart = if (startPart.isEmpty()) 0 else toInt(evalExpr(startPart, env, lineNum), lineNum)
        val rawEnd = if (endPart.isEmpty()) size else toInt(evalExpr(endPart, env, lineNum), lineNum)
        val s = (if (rawStart < 0) size + rawStart else rawStart).coerceIn(0, size)
        val e = (if (rawEnd < 0) size + rawEnd else rawEnd).coerceIn(s, size)
        return when (target) {
            is List<*> -> target.subList(s, e).toMutableList()
            is String -> target.substring(s, e)
            else -> emptyList<Any?>()
        }
    }

    private fun applyBinaryOp(l: Any?, r: Any?, op: String, lineNum: Int): Any {
        if (op == "+") {
            if (l is String || r is String) return formatPythonValue(l) + formatPythonValue(r)
            if (l is List<*> && r is List<*>) return (l + r).toMutableList()
        }
        if (op == "*") {
            if (l is String && r is Long) return l.repeat(r.toInt().coerceIn(0, 500))
            if (l is Long && r is String) return r.repeat(l.toInt().coerceIn(0, 500))
        }
        val bothLong = l is Long && r is Long
        return when (op) {
            "+" -> if (bothLong) (l as Long) + (r as Long) else toDouble(l, lineNum) + toDouble(r, lineNum)
            "-" -> if (bothLong) (l as Long) - (r as Long) else toDouble(l, lineNum) - toDouble(r, lineNum)
            "*" -> if (bothLong) (l as Long) * (r as Long) else toDouble(l, lineNum) * toDouble(r, lineNum)
            "/" -> {
                val denom = toDouble(r, lineNum)
                if (denom == 0.0) throw PyError("Line $lineNum: ZeroDivisionError")
                toDouble(l, lineNum) / denom
            }
            "//" -> {
                val denom = toDouble(r, lineNum)
                if (denom == 0.0) throw PyError("Line $lineNum: ZeroDivisionError")
                floor(toDouble(l, lineNum) / denom).toLong()
            }
            "%" -> {
                val denom = toLong(r, lineNum)
                if (denom == 0L) throw PyError("Line $lineNum: ZeroDivisionError")
                toLong(l, lineNum) % denom
            }
            "**" -> {
                val res = toDouble(l, lineNum).pow(toDouble(r, lineNum))
                if (bothLong && (r as Long) >= 0) res.toLong() else res
            }
            else -> throw PyError("Line $lineNum: Unsupported operator '$op'")
        }
    }

    private fun compareValues(l: Any?, r: Any?, op: String, lineNum: Int): Boolean {
        return when (op) {
            "==" -> numbersEqual(l, r)
            "!=" -> !numbersEqual(l, r)
            "<" -> toDouble(l, lineNum) < toDouble(r, lineNum)
            "<=" -> toDouble(l, lineNum) <= toDouble(r, lineNum)
            ">" -> toDouble(l, lineNum) > toDouble(r, lineNum)
            ">=" -> toDouble(l, lineNum) >= toDouble(r, lineNum)
            else -> false
        }
    }

    private fun numbersEqual(a: Any?, b: Any?): Boolean {
        if (a is Number && b is Number) return a.toDouble() == b.toDouble()
        return a == b
    }

    private fun isTruthy(v: Any?): Boolean = when (v) {
        null -> false
        is Boolean -> v
        is Long -> v != 0L
        is Double -> v != 0.0
        is String -> v.isNotEmpty()
        is Collection<*> -> v.isNotEmpty()
        is Map<*, *> -> v.isNotEmpty()
        else -> true
    }

    private fun toLong(v: Any?, lineNum: Int): Long = when (v) {
        is Long -> v
        is Int -> v.toLong()
        is Double -> v.toLong()
        is Boolean -> if (v) 1L else 0L
        is String -> v.trim().toLongOrNull() ?: throw PyError("Line $lineNum: ValueError int('$v')")
        else -> throw PyError("Line $lineNum: TypeError converting to int")
    }

    private fun toInt(v: Any?, lineNum: Int): Int = toLong(v, lineNum).toInt()

    private fun toDouble(v: Any?, lineNum: Int): Double = when (v) {
        is Double -> v
        is Long -> v.toDouble()
        is Int -> v.toDouble()
        is Boolean -> if (v) 1.0 else 0.0
        is String -> v.trim().toDoubleOrNull() ?: throw PyError("Line $lineNum: ValueError float('$v')")
        else -> throw PyError("Line $lineNum: TypeError converting to float")
    }

    private fun toDoubleOrString(v: Any?): String = when (v) {
        is Number -> "%020.6f".format(v.toDouble())
        else -> formatPythonValue(v)
    }

    private fun toList(v: Any?, lineNum: Int): List<Any?> = when (v) {
        is List<*> -> v
        is String -> v.map { it.toString() }
        is Map<*, *> -> v.keys.toList()
        else -> throw PyError("Line $lineNum: TypeError: object is not iterable")
    }

    private fun formatPythonValue(v: Any?): String = when (v) {
        null -> "None"
        is Boolean -> if (v) "True" else "False"
        is List<*> -> v.joinToString(", ", "[", "]") { item ->
            if (item is String) "'$item'" else formatPythonValue(item)
        }
        is Map<*, *> -> v.entries.joinToString(", ", "{", "}") { (k, value) ->
            val ks = if (k is String) "'$k'" else formatPythonValue(k)
            val vs = if (value is String) "'$value'" else formatPythonValue(value)
            "$ks: $vs"
        }
        else -> v.toString()
    }

    // --- Scanning helpers that respect quotes and bracket nesting ---

    private fun scanTopLevel(expr: String, action: (Int) -> Boolean): Int {
        var depth = 0
        var inSingle = false
        var inDouble = false
        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            if (c == '\\' && (inSingle || inDouble)) { i += 2; continue }
            if (c == '\'' && !inDouble) inSingle = !inSingle
            else if (c == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                when (c) {
                    '(', '[', '{' -> depth++
                    ')', ']', '}' -> depth--
                }
                if (depth == 0 && action(i)) return i
            }
            i++
        }
        return -1
    }

    private fun splitTopLevel(expr: String, delimiter: Char): List<String> {
        val parts = mutableListOf<String>()
        var start = 0
        var depth = 0
        var inSingle = false
        var inDouble = false
        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            if (c == '\\' && (inSingle || inDouble)) { i += 2; continue }
            if (c == '\'' && !inDouble) inSingle = !inSingle
            else if (c == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                when (c) {
                    '(', '[', '{' -> depth++
                    ')', ']', '}' -> depth--
                    delimiter -> if (depth == 0) {
                        parts.add(expr.substring(start, i))
                        start = i + 1
                    }
                }
            }
            i++
        }
        parts.add(expr.substring(start))
        return parts
    }

    private fun findTopLevelToken(expr: String, token: String): Int {
        return scanTopLevel(expr) { i -> expr.startsWith(token, i) }
    }

    private fun findAssignmentEquals(expr: String): Int {
        return scanTopLevel(expr) { i ->
            expr[i] == '=' &&
                (i == 0 || expr[i - 1] !in listOf('=', '!', '<', '>', '+', '-', '*', '/')) &&
                (i + 1 >= expr.length || expr[i + 1] != '=')
        }
    }

    private fun findTopLevelComparison(expr: String, op: String): Int {
        return scanTopLevel(expr) { i ->
            if (!expr.startsWith(op, i)) return@scanTopLevel false
            if (op == "<" && expr.startsWith("<=", i)) return@scanTopLevel false
            if (op == ">" && expr.startsWith(">=", i)) return@scanTopLevel false
            true
        }
    }

    private fun findTopLevelKeyword(expr: String, kw: String): Int {
        return scanTopLevel(expr) { i ->
            if (!expr.startsWith(kw, i)) return@scanTopLevel false
            val beforeOk = i == 0 || !expr[i - 1].isLetterOrDigit() && expr[i - 1] != '_'
            val afterIdx = i + kw.length
            val afterOk = afterIdx >= expr.length || (!expr[afterIdx].isLetterOrDigit() && expr[afterIdx] != '_')
            beforeOk && afterOk
        }
    }

    private fun findRightmostAddSub(expr: String): Pair<Int, String>? {
        var found: Pair<Int, String>? = null
        scanTopLevel(expr) { i ->
            val c = expr[i]
            if ((c == '+' || c == '-') && i > 0) {
                val prev = expr.substring(0, i).trimEnd().lastOrNull()
                if (prev != null && prev !in listOf('+', '-', '*', '/', '%', '(', '[', '{', ',', '=', '<', '>', '!')) {
                    found = i to c.toString()
                }
            }
            false
        }
        return found
    }

    private fun findRightmostMulDiv(expr: String): Pair<Int, String>? {
        var found: Pair<Int, String>? = null
        scanTopLevel(expr) { i ->
            when {
                expr.startsWith("//", i) -> found = i to "//"
                expr.startsWith("**", i) -> {}
                expr[i] == '*' && (i == 0 || expr[i - 1] != '*') && (i + 1 >= expr.length || expr[i + 1] != '*') -> found = i to "*"
                expr[i] == '/' && (i == 0 || expr[i - 1] != '/') && (i + 1 >= expr.length || expr[i + 1] != '/') -> found = i to "/"
                expr[i] == '%' -> found = i to "%"
            }
            false
        }
        return found
    }

    private fun findLastTopLevelDot(expr: String): Int {
        var lastDot = -1
        scanTopLevel(expr) { i ->
            if (expr[i] == '.') {
                val prev = expr.getOrNull(i - 1)
                val next = expr.getOrNull(i + 1)
                if (!(prev?.isDigit() == true && next?.isDigit() == true)) {
                    lastDot = i
                }
            }
            false
        }
        return lastDot
    }

    private fun matchingClose(expr: String, openIdx: Int): Int {
        val openChar = expr[openIdx]
        val closeChar = when (openChar) { '(' -> ')'; '[' -> ']'; '{' -> '}'; else -> return -1 }
        var depth = 0
        var inSingle = false
        var inDouble = false
        var i = openIdx
        while (i < expr.length) {
            val c = expr[i]
            if (c == '\\' && (inSingle || inDouble)) { i += 2; continue }
            if (c == '\'' && !inDouble) inSingle = !inSingle
            else if (c == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                if (c == openChar) depth++
                else if (c == closeChar) {
                    depth--
                    if (depth == 0) return i
                }
            }
            i++
        }
        return -1
    }

    private fun findMatchingOpen(expr: String, closeIdx: Int): Int {
        val closeChar = expr[closeIdx]
        val openChar = when (closeChar) { ')' -> '('; ']' -> '['; '}' -> '{'; else -> return -1 }
        var depth = 0
        var inSingle = false
        var inDouble = false
        var i = closeIdx
        while (i >= 0) {
            val c = expr[i]
            if (c == '\'' && !inDouble) inSingle = !inSingle
            else if (c == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                if (c == closeChar) depth++
                else if (c == openChar) {
                    depth--
                    if (depth == 0) return i
                }
            }
            i--
        }
        return -1
    }
}
