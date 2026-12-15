time set noon
execute as @a[tag=!ietest2] at @s run function ietest:setup
scoreboard objectives add ietimer dummy
scoreboard players add #t ietimer 1
execute if score #t ietimer matches 160 run tp @a 4 202.5 0 facing 4 200 6
execute if score #t ietimer matches 320 run tp @a 20 202.5 0 facing 20 200 6
execute if score #t ietimer matches 480 run tp @a 4 202.5 6 facing 4 200 12
execute if score #t ietimer matches 640 run tp @a 20 202.5 6 facing 20 200 12
execute if score #t ietimer matches 800 run tp @a 4 202.5 12 facing 4 200 18
execute if score #t ietimer matches 960 run tp @a 20 202.5 12 facing 20 200 18
execute if score #t ietimer matches 1120 run tp @a 4 202.5 18 facing 4 200 24
execute if score #t ietimer matches 1280 run tp @a 20 202.5 18 facing 20 200 24
execute if score #t ietimer matches 1440.. run scoreboard players set #t ietimer 0
