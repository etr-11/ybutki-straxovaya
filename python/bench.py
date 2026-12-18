from timeit import repeat
from claims_dates import process_texts
for n in (1000,2000,4000,8000):
    for prefix in ("освобождение от работы 01.03.2025 10.03.2025 ", "неизвестный документ "):
        files={"page":prefix.ljust(n,"я")}
        times=repeat(lambda:process_texts(files,"ВУТ"),number=5,repeat=3)
        print(n,prefix[:12],min(times)*200,"ms/page")
