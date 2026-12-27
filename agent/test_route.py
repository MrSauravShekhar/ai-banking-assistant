import unittest
from unittest.mock import patch
from route import build


class RouterTest(unittest.TestCase):
    @patch("route.urlopen")
    def test_routing(self, request):
        request.return_value.__enter__.return_value.read.return_value = b'{"answer":"demo"}'
        graph = build()
        for question, endpoint in [("My balance?", "agent"), ("Card policy?", "ask")]:
            result = graph.invoke({"question": question})
            self.assertEqual(result["response"]["answer"], "demo")
            self.assertTrue(request.call_args.args[0].full_url.endswith("/" + endpoint))
