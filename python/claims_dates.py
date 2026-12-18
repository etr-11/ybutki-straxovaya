from datetime import date, timedelta
import regex

def fuzzy_find(phrase, text, pos=0):
    errors = max(1, len(phrase) // 6)
    pattern = r"(?:" + regex.escape(phrase) + r"){e<=" + str(errors) + r"}"
    return regex.search(pattern, text, regex.BESTMATCH, pos=pos)

def merge_first(periods, problems):
    if not periods:
        return None
    periods = sorted(periods)
    start, end = periods[0]
    for s, e in periods[1:]:
        if s <= end + timedelta(days=1):
            end = max(end, e)
        else:
            problems.append("разрыв: после " + end.strftime("%d.%m.%Y") + " следующий с " + s.strftime("%d.%m.%Y"))
            break
    return start.strftime("%d.%m.%Y"), end.strftime("%d.%m.%Y")

def check_event(event_type, result):
    """Соответствует ли извлечённое типу события; возвращает список причин."""
    need = {"ВУТ": "ПЕРИОД_С", "ПУТ": "ИНВАЛИДНОСТЬ", "СМЕРТЬ": "СМЕРТЬ"}[event_type]
    return [] if result[need] else ["для события " + event_type + " нет нужной даты"]

MONTHS = "января февраля марта апреля мая июня июля августа сентября октября ноября декабря".split()
RULES = [
    ("дата установления", "группа инвалидности", "ИНВАЛИДНОСТЬ"),
    ("умер", "место", "СМЕРТЬ"),
    ("освобождение от работы", "к работе", "ВУТ"),
    ("период нетрудоспособности", "дней", "ВУТ"),
    ("снилс", "", "ВУТ"),
    ("номер элн", "", "ВУТ"),
    ("номер лн", "", "ВУТ"),
    ("электронный листок", "", "ВУТ"),
    ("тип элн", "", "ВУТ"),
]

def normalize(text):
    return " ".join(text.lower().replace("ё","е").translate(
        str.maketrans("aceopxykmtb","асеорхукмтв")).split())

def find_dates(text):
    return regex.findall(r"(?<!\d)\d{1,2}(?:[.,-]\d{1,2}[.,-]| [а-я]+ )\d{4}(?!\d)",text)

def extract_dates(text, match, stop, before=False):
    part = text[:match.start()] if before else text[match.end():]
    end = fuzzy_find(stop,part) if stop else None
    return find_dates(part[:end.start()] if end else part)

def find_by_rules(text):
    for marker,stop,kind in RULES:
        match = (regex.search(r"\b"+marker+r"\b",text)
                 if len(marker)<=5 else fuzzy_find(marker,text))
        if match:
            return kind,extract_dates(text,match,stop,marker=="тип элн")
    return None,[]

def parse(value):
    day,month,year = regex.split(r"[., -]",value)
    return date(int(year),int(month) if month.isdigit() else MONTHS.index(month)+1,int(day))

def to_periods(dates, problems):
    if len(dates)%2:
        problems.append("нечётное число дат")
        return []
    pairs = list(zip(dates[::2],dates[1::2]))
    if any(a>b for a,b in pairs):
        problems.append("начало позже конца")
        return []
    return pairs

def process_texts(files,event_type):
    """Словарь: имя файла -> текст или список страниц одного документа."""
    result = dict.fromkeys(["ПЕРИОД_С","ПЕРИОД_ПО","ИНВАЛИДНОСТЬ","СМЕРТЬ"])
    periods,problems = [],[]
    for pages in files.values():
        text = pages if isinstance(pages,str) else " ".join(pages)
        kind,raw = find_by_rules(normalize(text))
        if not kind:
            problems.append("тип не определён")
            continue
        if not raw:
            problems.append("даты не найдены")
            continue
        try:
            dates = [parse(x) for x in raw]
        except ValueError:
            problems.append("неверная дата")
            continue
        if kind == "ВУТ":
            periods.extend(to_periods(dates,problems))
        else:
            for day in dates:
                value = day.strftime("%d.%m.%Y")
                if result[kind] and result[kind]!=value:
                    problems.append("разные даты")
                result[kind]=value
    merged = merge_first(periods,problems)
    if merged:
        result["ПЕРИОД_С"],result["ПЕРИОД_ПО"]=merged
    problems.extend(check_event(event_type,result))
    result.update(ПРОВЕРИТЬ=bool(problems),ПРИЧИНЫ=problems)
    return result

def missing_documents(event,attached):
    required = ["заявление","паспорт","согласие",{
        "ВУТ":"листок нетрудоспособности","ПУТ":"справка МСЭ","СМЕРТЬ":"свидетельство о смерти"}[event]]
    names = {normalize(x) for x in attached}
    return [x for x in required if normalize(x) not in names]

def build_request(missing):
    return "Просим предоставить: "+", ".join(missing) if missing else ""

if __name__=="__main__":
    print(process_texts({"листок":["Освобождение от работы","01.03.2025 - 10.03.2025"]},"ВУТ"))
