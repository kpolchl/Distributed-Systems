from typing import List
from fastapi import FastAPI

app=FastAPI( )

from pydantic import BaseModel

class Option(BaseModel):
    id: int
    text: str
    votes: int = 0

class Doodle(BaseModel):
    id: int
    title:str
    description: str
    options: List[Option]


class Vote(BaseModel):
    option_ids: List[int] = []



doodles = {}

@app.get("/")
async def root() :
    return {"message" : "Welcome to Doodle"}

#doodle cration
@app.post("/doodles")
async def create_doodle(doodle: Doodle):
    doodles[doodle.id] = doodle
    return doodle

@app.get("/doodles")
async def get_doodles():
    return doodles

@app.get("/doodles/{doodle_id}")
def get_doodle(doodle_id: int):
    doodle = doodles.get(doodle_id)
    return doodle

@app.put("/doodles/{doodle_id}")
def update_doodle(doodle_id: int, doodle: Doodle):
    doodles[doodle_id] = doodle
    return doodle

@app.delete("/doodles/{doodle_id}")
def delete_doodle(doodle_id: int):
    del doodles[doodle_id]
    return {"message" : "Deleted doodle"}

#casting vote
@app.post("/doodles/{doodle_id}/vote")
async def create_vote(doodle_id: int, vote: Vote):
    doodle = doodles.get(doodle_id)
    for option in doodle.options:
        if option.id in vote.option_ids:
            option.votes += 1
    return { "message" : "Vote added" }

#getting result
@app.get("/doodles/{doodle_id}/results")
def results(doodle_id: int):
    doodle = doodles.get(doodle_id)

    return doodle.options