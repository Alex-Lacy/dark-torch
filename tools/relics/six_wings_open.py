"""The Six Wings in level flight. Local +Y runs along each bone or quill."""
from sculpt import hexes
from worn import Worn

IVORY = hexes('938e80 bdb9aa dad8cb f2f0e6 fffef6 ffffff')
GOLD = hexes('865423 b07a32 cc9942 e6bb63 f5da91 fff1c1')
EYE = ('.ggggg.', 'gwbbbwg', 'wwb#bww', 'gwb#bwg', '.ggggg.')
INK = dict(zip('wgb#', hexes('fffdf1 cc9942 4383a4 171622')))


def plumage(eye, bone):
    def paint(s):
        if s.face in ('top', 'bottom'):
            return GOLD[2] if bone else None
        y, h = s.y, s.h
        if s.face in ('left', 'right'):
            if not bone and y >= h * .65:
                return None
            return (GOLD if bone and y < h*.55 else IVORY)[1 if s.face == 'left' else 2]
        x = s.x - s.w//2
        edge = s.w//2 - abs(x)
        if eye and 0 <= y-eye < len(EYE) and abs(x) <= 3:
            mark = EYE[y-eye][x+3]
            if mark != '.':
                return INK[mark]
        # The vane narrows in steps, with a split just before the point.
        if not bone:
            if h-y <= abs(x)*abs(x)*.53 or (edge < 2 and y + edge == h*2//3):
                return None
        barbs = (y + abs(x)) % 7
        shade = 1 if edge == 0 else 2 if edge == 1 else 5 if x == 0 else 4 if x < 0 else 3
        if barbs < 2 and edge and x:
            shade -= 1
        if y + abs(x) < h*(.68 if bone else .23):
            return GOLD[shade]
        return IVORY[shade]
    return paint


def quill(width, length, eye=0, depth=1, bone=False, *, grow=0, offset=0):
    return (-width/2, -1, offset-depth/2, width, length, depth, plumage(eye, bone),
            {'share': (width, length, eye, depth, bone), 'grow': grow})


def flight(state, down):
    w = Worn('six_wings/' + state, 91)
    for side in (-1, 1):
        def joint(parent, at, turn, box, lift=0, head=False):
            x, y, z = at
            return w.on('head' if head else 'body', (side*x, y, z), box, under=parent,
                        rot=(lift, 0, side*turn), over=(0, 0, -1 if head else 1))

        # The elbow leads the stroke. The wrist bends forward and drops farther.
        arm = joint(None, (1.6, 3, 3.13), -80, quill(9, 26, 6, 3, True), -7 if down else 22)
        wrist = joint(arm, (0, 11.5, 0), -34, quill(9, 30, 11, 3, True), -29 if down else -7)
        # Shingle the primaries from the leading edge to the inner web.
        for i, (reach, turn, length) in enumerate((
                (13, -5, 64), (13, 6, 56), (11, 17, 56), (11, 28, 46),
                (10, 37, 46), (8, 47, 46), (6, 57, 38), (4, 66, 38), (2, 76, 38))):
            joint(wrist, (0, reach, (i-4)*.31), turn, quill(11, length))
        for i, angle in enumerate((23, 34, 47, 61)):
            joint(arm, (0, 11-i*2.1, .51-i*.32), angle, quill(11, 38 if i < 2 else 30))
        for i, angle in enumerate((16, 37, 58, 79)):
            joint(wrist, (0, 12-3*i, -1.36-i*.32), angle, quill(9, 22, 5))

        # A crook round each temple carries both the crest and the crossing brow.
        temple = joint(None, (3.6, -2, 2.6), -141, quill(7, 12, 3, 3, True), head=True)
        bridge = joint(temple, (0, 5.4, 0), 141, quill(7, 18, 5, 3, True), -90, True)
        crown = joint(bridge, (0, 7.8, 0), 0, quill(7, 9, 2, 2, True, grow=-.3), 90, True)
        # Fan towards the centre. Stagger the two long tips where they cross.
        for i, (angle, lift, width, length) in enumerate((
                (-160, -32, 7, 22), (179, -38, 7, 30),
                (157, -43, 11, 30), (132, -46+side*4, 11, 38))):
            joint(crown, (0, 0, .62-i*.34), angle, quill(width, length), lift, True)
        joint(crown, (0, -.65, -.52+side*.34), 103, quill(5, 25), 3, True)

        # The tail opens outside the calves and closes again past the soles.
        hip = joint(None, (1.4, 8, 2.85), -31, quill(9, 26, 6, 3, True), 6)
        # Centre the cover on its staggered fan without moving the feather pivots.
        heel = joint(hip, (0, 12, 0), 51, quill(7, 14, 4, 3, True, grow=.28, offset=side*.72))
        for i, angle in enumerate((-49, -32, -14, 4, 24, 45)):
            joint(heel, (0, 4, .81-i*.32+side*.36), angle, quill(7, 30 if i < 4 else 36))


flight('open', False)
flight('beat', True)
