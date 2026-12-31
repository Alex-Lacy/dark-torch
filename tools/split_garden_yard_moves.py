"""Run after sculpt.py garden_yard_child. She has more movements than Java takes in one go ("code too large"), so each is put in a method of its own. The names stay as they were.

    python3 tools/split_garden_yard_moves.py [YardChildAnimations.java]"""
import pathlib
import re
import sys

file = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else pathlib.Path(__file__).parent.parent / 'src/main/java/darktorch/client/YardChildAnimations.java'
text = file.read_text()
found = re.compile(r'^    public static final AnimationDefinition (\w+) = (AnimationDefinition\.Builder.*?\.build\(\);)\n', re.S | re.M)
methods = []


def split(m):
    methods.append(f'    private static AnimationDefinition does_{m[1].lower()}() {{\n        return {m[2]}\n    }}\n')
    return f'    public static final AnimationDefinition {m[1]} = does_{m[1].lower()}();\n'


text = found.sub(split, text)
if methods:
    end = text.rindex('}')
    file.write_text(text[:end].rstrip('\n') + '\n\n' + '\n'.join(methods) + '}\n')
print(len(methods), 'movements split')
