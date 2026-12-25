"""Draws the picture of the music book, Hymns of the Fall (16x16): a small black hymnal lying open, a tune on its pages.
Run: python3 tools/draw_hymn_book.py"""
from PIL import Image

OUT = 'src/main/resources/assets/darktorch/textures/item/hymns_of_the_fall.png'
# k cover, K its lit edge, g gold corner, p page, P page in shade, s spine shadow, l stave line, n note, r ribbon, R its shadow
INK = {'k': '#17131c', 'K': '#3a3145', 'g': '#c9a047', 'G': '#8a6426', 'p': '#efe6cf', 'P': '#d3c6a8', 's': '#a8987a',
       'l': '#c9b48f', 'n': '#2a2030', 'r': '#b0262c', 'R': '#701820', 'e': '#8f8166'}
ROWS = [
    '................',
    '..ppp......ppp..',
    'gKppppps.sppppKg',
    'KppppppsspppppPk',
    'KplnllpssnnnnnPk',
    'KppnpppssnpppnPk',
    'KpllnlpssnpppnPk',
    'KppppppssnpppnPk',
    'KpnlllpsnnppnnPk',
    'KppppnPsnnppnnPk',
    'KpllllPsspppppPk',
    'KPppppPssPppppPk',
    'gePPPPPssPPPPPeg',
    'GkeeeeesseeeeekG',
    '.kkkkkkrrkkkkkk.',
    '.......rR.......',
]


def draw():
    img = Image.new('RGBA', (16, 16))
    for y, row in enumerate(ROWS):
        assert len(row) == 16, (y, len(row))
        for x, c in enumerate(row):
            if c != '.':
                img.putpixel((x, y), tuple(int(INK[c][i:i + 2], 16) for i in (1, 3, 5)) + (255,))
    return img


if __name__ == '__main__':
    draw().save(OUT)
