import importlib.util
import pathlib
import unittest

RUNNER_PATH = pathlib.Path(__file__).parents[1] / "app" / "src" / "main" / "python" / "runner.py"
SPEC = importlib.util.spec_from_file_location("python_studio_runner", RUNNER_PATH)
runner = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(runner)


class InputProvider:
    def __init__(self, values):
        self.values = iter(values)

    def readLine(self, prompt):
        return next(self.values)


class Debugger:
    def __init__(self, commands):
        self.commands = iter(commands)
        self.pauses = []

    def pause(self, line, variables, reason):
        self.pauses.append((line, variables, reason))
        return next(self.commands)


class RunnerTests(unittest.TestCase):
    def test_input_is_interactive_and_restored(self):
        import builtins
        original_input = builtins.input
        output = runner.run_code(
            'name = input("Name? ")\nprint("Hello", name)',
            InputProvider(["Ada"]),
        )
        self.assertIn("Name? Hello Ada", output)
        self.assertIs(builtins.input, original_input)

    def test_breakpoint_and_step_report_lines_and_locals(self):
        debugger = Debugger(["step", "continue"])
        output = runner.debug_code(
            "number = 4\nresult = number + 3\nprint(result)",
            [2],
            debugger,
        )
        self.assertEqual(output.strip(), "7")
        self.assertEqual([pause[0] for pause in debugger.pauses], [2, 3])
        self.assertIn("number = 4", debugger.pauses[0][1])
        self.assertEqual(debugger.pauses[0][2], "Punto de interrupción")
        self.assertEqual(debugger.pauses[1][2], "Paso")

    def test_debugger_can_stop_execution(self):
        debugger = Debugger(["stop"])
        output = runner.debug_code("value = 1\nprint('unreachable')", [1], debugger)
        self.assertIn("Ejecución detenida", output)
        self.assertNotIn("unreachable", output)


if __name__ == "__main__":
    unittest.main()
