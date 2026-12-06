import importlib.util
import pathlib
import sys
import types
import unittest

RUNNER_PATH = pathlib.Path(__file__).parents[1] / "app" / "src" / "main" / "python" / "runner.py"
SPEC = importlib.util.spec_from_file_location("python_studio_runner", RUNNER_PATH)
runner = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(runner)


class StudioBridge(types.ModuleType):
    def __init__(self):
        super().__init__("_studio")
        self.inputs = []
        self.pauses = []
        self.commands = iter([])

    def read_input(self, prompt):
        self.inputs.append(prompt)
        return "Ada"

    def debug_pause(self, line, variables, reason):
        self.pauses.append((line, variables, reason))
        return next(self.commands, "continue")


class RunnerTests(unittest.TestCase):
    def setUp(self):
        self.bridge = StudioBridge()
        sys.modules["_studio"] = self.bridge

    def tearDown(self):
        sys.modules.pop("_studio", None)

    def test_input_uses_android_callback(self):
        import builtins
        original_input = builtins.input
        output = runner.run_code('name = input("Name? ")\nprint("Hello", name)')
        self.assertIn("Name? Hello Ada", output)
        self.assertEqual(self.bridge.inputs, ["Name? "])
        self.assertIs(builtins.input, original_input)

    def test_breakpoint_and_step_report_lines_and_locals(self):
        self.bridge.commands = iter(["step", "continue"])
        output = runner.debug_code(
            "number = 4\nresult = number + 3\nprint(result)",
            [2],
        )
        self.assertEqual(output.strip(), "7")
        self.assertEqual([pause[0] for pause in self.bridge.pauses], [2, 3])
        self.assertIn("number = 4", self.bridge.pauses[0][1])
        self.assertEqual(self.bridge.pauses[0][2], "Punto de interrupción")
        self.assertEqual(self.bridge.pauses[1][2], "Paso")

    def test_debugger_can_stop_execution(self):
        self.bridge.commands = iter(["stop"])
        output = runner.debug_code("value = 1\nprint('unreachable')", [1])
        self.assertIn("Ejecución detenida", output)
        self.assertNotIn("unreachable", output)

    def test_unknown_pip_action_is_reported(self):
        self.assertIn("desconocida", runner.pip_action("unknown"))


if __name__ == "__main__":
    unittest.main()
