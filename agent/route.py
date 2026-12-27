"""Optional CLI for routing policy and demo-account questions."""
import json
import os
import re
import sys
from typing import TypedDict
from urllib.request import Request, urlopen

from langgraph.graph import StateGraph, START, END


class State(TypedDict, total=False):
    question: str
    response: dict


def route(state: State) -> str:
    pattern = r"\b(balance|recent transactions|last transactions|my transactions)\b"
    return "agent" if re.search(pattern, state["question"], re.I) else "ask"


def call(endpoint):
    def send(state):
        base = os.getenv("BANK_URL", "http://localhost:8080")
        request = Request(f"{base}/api/v1/ai/{endpoint}",
                          json.dumps({"question": state["question"]}).encode(),
                          {"Content-Type": "application/json"})
        with urlopen(request, timeout=180) as result:
            return {"response": json.load(result)}
    return send


def build():
    graph = StateGraph(State)
    for endpoint in ("ask", "agent"):
        graph.add_node(endpoint, call(endpoint))
        graph.add_edge(endpoint, END)
    graph.add_conditional_edges(START, route, ["ask", "agent"])
    return graph.compile()


if __name__ == "__main__":
    result = build().invoke({"question": " ".join(sys.argv[1:])})
    print(json.dumps(result["response"], indent=2))
