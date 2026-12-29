"""Paint the four clay bodies. The original rack, tiles and held tile are lossless inlays."""
import base64
from io import BytesIO
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/hod"
# Material, UV origin, width, height and depth in export order by atlas row.
LAYOUT = {
    'crooked': [
        ('wood', 0, 0, 2, 23, 10),
        ('wood', 24, 0, 2, 23, 10),
        ('wood', 48, 0, 9, 24, 9),
        ('clay', 84, 0, 13, 17, 14),
        ('light', 138, 0, 3, 18, 10),
        ('clay', 164, 0, 12, 15, 12),
        ('page_arm_right', 212, 0, 10, 17, 10),
        ('dark', 164, 27, 18, 14, 12),
        ('dark', 84, 31, 14, 12, 14),
        ('dark', 0, 33, 9, 16, 9),
        ('clay', 36, 33, 12, 12, 12),
        ('clay', 168, 53, 5, 10, 13),
        ('wood', 224, 27, 2, 20, 2),
        ('page_waist', 204, 64, 14, 12, 9),
        ('light', 92, 78, 13, 5, 14),
        ('light', 0, 58, 9, 13, 5),
        ('wood', 232, 27, 2, 16, 2),
        ('dark', 140, 28, 5, 13, 5),
        ('wood', 140, 46, 4, 14, 4),
        ('dark', 168, 76, 7, 11, 7),
        ('dark', 0, 83, 11, 7, 11),
        ('dark_hip', 196, 85, 15, 7, 10),
        ('page_chest', 146, 78, 8, 15, 2),
        ('dark', 44, 83, 12, 5, 12),
        ('clay', 166, 94, 7, 11, 5),
        ('wood', 240, 27, 2, 14, 2),
        ('wood', 146, 95, 4, 11, 4),
        ('wood', 92, 97, 6, 9, 6),
        ('page_fore_right', 44, 100, 11, 4, 11),
        ('wood_peg', 156, 46, 2, 12, 2),
        ('wood_peg', 28, 58, 2, 12, 2),
        ('page_back', 0, 101, 16, 12, 2),
        ('clay', 116, 97, 6, 8, 6),
        ('clay', 190, 102, 7, 7, 7),
        ('clay', 218, 102, 8, 6, 8),
        ('light', 140, 110, 7, 7, 7),
        ('dark', 88, 112, 9, 3, 11),
        ('light', 168, 110, 7, 9, 4),
        ('light', 0, 115, 3, 8, 5),
        ('dark', 16, 115, 4, 9, 4),
        ('light', 32, 115, 9, 10, 3),
        ('clay', 36, 57, 5, 7, 5),
        ('dark', 56, 57, 7, 3, 9),
        ('page_arm_left', 88, 57, 5, 7, 5),
        ('dark', 108, 57, 7, 5, 7),
        ('clay', 56, 115, 7, 5, 7),
        ('light_hand', 190, 116, 7, 7, 4),
        ('clay', 212, 116, 7, 6, 5),
        ('wood', 252, 0, 1, 10, 1),
        ('light_hand', 240, 43, 1, 8, 2),
        ('clay', 128, 124, 8, 6, 4),
        ('clay', 236, 116, 5, 5, 5),
        ('page_fore_left', 152, 124, 6, 4, 6),
        ('light_hand', 246, 43, 1, 7, 2),
        ('page_cheek', 204, 53, 7, 7, 2),
        ('light', 84, 126, 5, 5, 4),
        ('light_hand', 232, 45, 1, 6, 2),
        ('light', 156, 60, 1, 6, 2),
        ('light', 28, 72, 3, 5, 3),
        ('light_hand', 248, 27, 1, 5, 2),
        ('light_hand', 246, 85, 2, 4, 3),
        ('light', 176, 123, 4, 4, 3),
        ('light', 162, 60, 1, 5, 2),
        ('light', 250, 63, 1, 5, 2),
        ('light', 128, 111, 3, 4, 3),
        ('light', 102, 126, 3, 4, 3),
    ],
    'stone': [
        ('wood', 0, 0, 2, 32, 21),
        ('clay', 46, 0, 10, 24, 25),
        ('dark', 116, 0, 32, 19, 23),
        ('page_waist', 116, 42, 28, 17, 20),
        ('clay', 46, 49, 14, 19, 14),
        ('wood', 0, 53, 11, 18, 11),
        ('dark_hip', 102, 79, 29, 7, 21),
        ('clay', 202, 79, 13, 14, 14),
        ('light', 0, 82, 10, 5, 20),
        ('wood', 226, 0, 2, 22, 2),
        ('light', 212, 42, 3, 12, 12),
        ('dark', 0, 107, 11, 13, 11),
        ('dark', 44, 107, 12, 11, 12),
        ('page_arm_left', 92, 107, 12, 11, 12),
        ('light', 140, 107, 15, 5, 16),
        ('clay', 202, 107, 12, 9, 12),
        ('wood', 70, 130, 11, 9, 11),
        ('dark', 70, 150, 13, 7, 13),
        ('wood_peg', 234, 0, 2, 17, 2),
        ('page_back', 122, 150, 30, 17, 2),
        ('page_chest', 60, 82, 15, 17, 2),
        ('clay', 186, 150, 13, 6, 13),
        ('dark', 0, 156, 14, 3, 16),
        ('dark', 122, 169, 14, 5, 14),
        ('clay', 114, 130, 12, 5, 12),
        ('page_fore_left', 178, 169, 13, 4, 13),
        ('clay', 0, 131, 15, 10, 6),
        ('dark', 60, 170, 12, 10, 6),
        ('light', 226, 24, 10, 12, 3),
        ('light_hand', 212, 66, 7, 7, 4),
        ('light_hand', 242, 0, 1, 8, 2),
        ('light', 42, 131, 11, 7, 3),
        ('light', 234, 66, 4, 6, 4),
        ('light_hand', 248, 0, 1, 7, 2),
        ('dark', 182, 137, 12, 6, 3),
        ('light', 212, 137, 13, 5, 4),
        ('light', 0, 175, 12, 5, 4),
        ('light', 162, 138, 4, 5, 4),
        ('light_hand', 248, 9, 1, 6, 2),
        ('clay', 102, 49, 4, 5, 3),
        ('light_hand', 242, 10, 1, 5, 2),
        ('light_hand', 242, 17, 2, 4, 3),
        ('page_arm_right', 64, 222, 12, 11, 12),
        ('page_fore_right', 0, 222, 13, 4, 13),
    ],
    'fire': [
        ('wood', 0, 0, 2, 24, 7),
        ('wood', 18, 0, 2, 24, 7),
        ('dark_core', 36, 0, 13, 15, 9),
        ('coal', 80, 0, 11, 12, 12),
        ('wood_smoke', 126, 0, 3, 18, 3),
        ('wood_smoke', 138, 0, 3, 18, 3),
        ('page_waist', 150, 0, 8, 13, 6),
        ('dark_cold', 178, 0, 4, 15, 4),
        ('dark_cold', 194, 0, 4, 15, 4),
        ('kiln_heart', 210, 0, 9, 16, 2),
        ('ash', 232, 0, 5, 14, 3),
        ('coal', 232, 17, 2, 11, 6),
        ('ash', 210, 18, 5, 14, 3),
        ('coal', 150, 19, 2, 11, 6),
        ('wood_cold', 166, 19, 3, 13, 3),
        ('light_smoke', 178, 19, 3, 12, 4),
        ('ash_smoke', 192, 19, 4, 13, 3),
        ('dark_smoke', 126, 21, 3, 13, 3),
        ('wood_cold', 138, 21, 3, 13, 3),
        ('light_smoke', 36, 24, 3, 12, 4),
        ('ash_smoke', 50, 24, 4, 13, 3),
        ('dark_smoke', 64, 24, 3, 13, 3),
        ('wood_core', 248, 0, 2, 13, 2),
        ('wood_core', 248, 15, 2, 13, 2),
        ('page_back', 76, 24, 11, 13, 2),
        ('clay_cold', 102, 24, 5, 10, 5),
        ('page_arm_left', 0, 31, 4, 11, 4),
        ('clay_cold', 16, 31, 5, 10, 5),
        ('page_arm_right', 226, 34, 4, 11, 4),
        ('dark_cold', 166, 35, 10, 7, 7),
        ('clay_rim_r', 200, 35, 3, 8, 6),
        ('wood', 226, 18, 1, 12, 2),
        ('clay_rim_l', 122, 37, 3, 8, 6),
        ('wood', 248, 30, 1, 12, 2),
        ('ash_smoke', 150, 36, 2, 12, 2),
        ('ash_smoke', 158, 36, 2, 12, 2),
        ('ash', 76, 39, 3, 10, 3),
        ('ash', 88, 39, 3, 10, 3),
        ('clay_cold', 100, 39, 4, 9, 4),
        ('clay_smoke', 36, 40, 6, 7, 6),
        ('clay_smoke', 60, 40, 4, 9, 4),
        ('clay_cold', 0, 46, 4, 9, 4),
        ('clay_smoke', 166, 49, 6, 7, 6),
        ('clay_smoke', 16, 46, 4, 9, 4),
        ('clay', 190, 49, 3, 7, 5),
        ('clay', 206, 49, 3, 7, 5),
        ('light_hand', 222, 49, 7, 7, 4),
        ('dark_smoke', 116, 51, 6, 5, 6),
        ('dark_smoke', 140, 51, 6, 5, 6),
        ('light_hand', 242, 34, 1, 8, 2),
        ('clay_rim_r', 76, 52, 4, 6, 4),
        ('clay_rim_l', 92, 52, 4, 6, 4),
        ('light_smoke', 244, 44, 3, 7, 3),
        ('light_smoke', 32, 53, 3, 7, 3),
        ('light_hand', 144, 37, 1, 7, 2),
        ('kiln', 44, 53, 6, 7, 2),
        ('light_cold', 60, 53, 4, 5, 4),
        ('dark_cold', 0, 59, 6, 3, 6),
        ('ash_smoke', 222, 60, 5, 4, 5),
        ('light_cold', 190, 61, 4, 5, 4),
        ('dark_cold', 44, 62, 6, 3, 6),
        ('ash_smoke', 68, 62, 5, 4, 5),
        ('light_hand', 116, 39, 1, 6, 2),
        ('coal_smoke', 108, 52, 1, 6, 2),
        ('coal_smoke', 244, 54, 1, 6, 2),
        ('light_hand', 250, 54, 1, 5, 2),
        ('light_hand', 206, 61, 2, 4, 3),
        ('coal_cold', 88, 62, 4, 2, 5),
        ('coal_smoke', 24, 59, 1, 5, 2),
        ('coal_smoke', 108, 60, 1, 5, 2),
        ('coal_cold', 114, 62, 4, 2, 5),
        ('coal_smoke', 216, 61, 1, 5, 2),
        ('coal_smoke', 250, 61, 1, 5, 2),
    ],
    'brother': [
        ('wood', 0, 0, 2, 24, 10),
        ('wood', 24, 0, 2, 24, 10),
        ('dark', 48, 0, 20, 15, 12),
        ('light', 112, 0, 14, 13, 14),
        ('wood', 168, 0, 6, 21, 6),
        ('wood', 192, 0, 6, 21, 6),
        ('page_waist', 48, 27, 16, 13, 9),
        ('light', 216, 0, 3, 15, 7),
        ('light', 236, 9, 3, 15, 7),
        ('page_chest', 98, 27, 17, 19, 2),
        ('dark', 136, 27, 7, 14, 7),
        ('page_arm_left', 164, 27, 7, 14, 7),
        ('dark', 192, 27, 6, 15, 6),
        ('dark', 216, 31, 7, 14, 7),
        ('page_arm_right', 0, 34, 7, 14, 7),
        ('dark', 158, 48, 6, 15, 6),
        ('wood', 98, 48, 6, 12, 6),
        ('clay', 122, 48, 7, 11, 7),
        ('wood', 182, 48, 6, 12, 6),
        ('clay', 158, 69, 7, 11, 7),
        ('dark_hip', 28, 49, 17, 7, 10),
        ('light', 186, 69, 9, 11, 6),
        ('light', 216, 69, 9, 11, 6),
        ('clay', 46, 75, 8, 9, 8),
        ('clay', 78, 75, 8, 9, 8),
        ('clay', 110, 75, 5, 12, 4),
        ('clay', 128, 75, 5, 12, 4),
        ('clay', 0, 79, 9, 7, 9),
        ('clay', 186, 86, 9, 7, 9),
        ('wood_peg', 244, 31, 2, 13, 2),
        ('wood_peg', 28, 34, 2, 13, 2),
        ('page_back', 146, 87, 18, 13, 2),
        ('clay', 222, 86, 7, 8, 7),
        ('clay', 110, 91, 7, 8, 7),
        ('dark', 206, 52, 9, 3, 11),
        ('dark', 36, 92, 9, 5, 9),
        ('dark', 138, 102, 9, 3, 11),
        ('dark', 72, 92, 9, 5, 9),
        ('clay', 0, 95, 7, 8, 5),
        ('clay', 222, 101, 7, 8, 5),
        ('light', 178, 102, 6, 9, 3),
        ('page_fore_left', 24, 106, 8, 4, 8),
        ('light', 196, 102, 6, 9, 3),
        ('page_fore_right', 56, 106, 8, 4, 8),
        ('light_hand', 0, 55, 7, 7, 4),
        ('clay', 88, 106, 5, 6, 5),
        ('clay', 108, 106, 5, 6, 5),
        ('light_hand', 36, 34, 1, 8, 2),
        ('light_hand', 236, 0, 1, 7, 2),
        ('mask', 178, 114, 12, 6, 3),
        ('light', 0, 108, 7, 5, 4),
        ('light', 208, 114, 7, 5, 4),
        ('light_hand', 242, 0, 1, 6, 2),
        ('light', 216, 22, 2, 6, 2),
        ('light', 224, 22, 2, 6, 2),
        ('light_hand', 42, 34, 1, 5, 2),
        ('light_hand', 246, 46, 2, 4, 3),
        ('light', 82, 49, 2, 4, 3),
        ('light', 230, 114, 8, 3, 4),
        ('light', 150, 48, 2, 5, 2),
        ('light', 246, 53, 2, 5, 2),
        ('light', 150, 55, 2, 5, 2),
        ('light', 82, 56, 2, 5, 2),
    ],
}

INLAYS = {
    'crooked': (
        (
            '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'
            'AAAASUVORK5CYII='
        ),
        (
            'iVBORw0KGgoAAAANSUhEUgAAAQAAAAEACAYAAABccqhmAAABFUlEQVR42u3BMQEAAADCoPVP7WsIoAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAeAMBPAAB2ClDBAAAAABJRU5E'
            'rkJggg=='
        ),
    ),
    'stone': (
        (
            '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'
            'MlcHrQAAAABJRU5ErkJggg=='
        ),
        (
            'iVBORw0KGgoAAAANSUhEUgAAAQAAAAEACAYAAABccqhmAAABFUlEQVR42u3BMQEAAADCoPVP7WsIoAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAeAMBPAAB2ClDBAAAAABJRU5E'
            'rkJggg=='
        ),
    ),
    'fire': (
        (
            'iVBORw0KGgoAAAANSUhEUgAAAQAAAAEACAYAAABccqhmAAAFtElEQVR42u3dsWtVVxgA8C/i7pBBhCAaQdJVdMsS'
            'O3VohrqVlmyCuCdL3Lro1kFEwaFYnItLp+hSHBrpaNOCUUQqDg7+Ba+DPeHk5Jx770ufIXn+fiC+3Lx778sL33e/'
            'c853XyIAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAACYDjPegoO1uXF31Prezw9/rW6/eOF8fH/91s7v6v6NK6ONp8/j4cafMxER6yuL'
            'o8eb2/H0+T9+n4zluLfgcLt44fyur9dXFkcvX7+LiIhvv/xiND83G9tv3sflS/Nx+dL86IeffpMEUAEcNg9ur44W'
            'Fs7F1taLKP+PiF2Pu/z1+9Odx9tv3kdExPzc7M42CYBxHPMWHKw8+NPXEbErEYwrJQIwBDjEUuCXQZ4ngTw5lPu2'
            'gj6vAEACOKRX/iHJIQV6HvC1fV+9/RAREWdOnYjtN+8lAQwBpmFoMHQ4cPnSfJw5dUIFgARwlIYAfRVA7fmt/ebn'
            'ZiOtAoAEcISHAa15gSFUAJgDOGJX/3IJsNzeuupb5gNgImYiPnaUDXnyq7cfBk08Pd7cnuiLTC2urTbara0X8eyP'
            'v3dty9tnW/u1Wm9/vP/L2Psd9PkmsR/MpOBPy0oRH5eWyq/LBFCOQdNSVD4hlS9V1ZJJefz8HPn3IyKuXf+uc1zc'
            'Kpn7Gm26Juby5w7p0us6fl+nX2vtv3z9kzpffm8B5gD2BGn5dQrIWhJIQV8L/r7k0jpHzdLyWjx5dHPXmvm11Xtx'
            '59bVzh9yaXltz7Ynj272vjlLy2tx59bVWFg4F9dW78WTRzd3vYZWMNbOl87ZCsr0s6RzDH2decCn/cr3CJoJoHaV'
            'bl3pu4YEZdCWx6s9rlUKrQogD64UFF0ddV3B3grQrmMOqRpS0OWJIg/u1vnS8fLgT/umJNTaL399ZfKAPsfOnDrR'
            'e/VP28rnlo9rzxlHrcrIj5UHRZkMWoHZt/aeB1QrgZRBNW6/fuv5rZWAMmHl9w2kf62W4a7XUN5/AMe7xuld5XhX'
            'shiyX9+xalVICvil5bU9lUBXSd4VFH3NNmWS6Rt795XrtTsByyFAK1G1biKq/ZxdcwqGBexUAEOCsqsiSMHaGgLU'
            'qovWMdNx8kqglkjKSqAMgvwqOc7VsRY0eUCWZX2+Xt/avy+Yh1yVy2P33Sew34qIz7AC6Lpit8r9IVVAa0IvrziG'
            'DhVevf1QHdfnlUB5Nc2v8LXxdxnMratna0KurB5aZXltW1+zT988RdeVf0iFYwhAMjO0B6Bv3D5uqZ9P9tUm/8ql'
            'x6+++boaZH1l7ZC78Pr2G3qL7n6uyGWw1j4kZMgSYrlk2Ld8aBmQiP8agfbb8DIN7t+4Mnr5+l2cPX0yIiLyxy3p'
            'I7la8kaoWk9F1+pJi8/745MkgAe3V0flpNIQ05IE1lcWmxVQnghS0J89fXJPkii/t5+78/oSgQTAJ0kAmxt3R12N'
            'MtNaQq6vLI5agTqJu+seb273znGk89Q+0CPflndZpk8ChoklgIi9y11lA0o5JjaGhKNv0OcBlLPWZpHhM0gA47TB'
            'AlOWAPq65IApSAB5R11fBSAhwPQ4HhF7bqhJd7QB023XH5ycxAHzJpm0FDak2WVoW7BlMJhwBVAG7v+RmmHyoN7v'
            '7cHJftqNgQEVQFcnXFJrmJnkR1GXf+Syr5Nufm7Wp+MCAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAADAgfkXf0hfe6fE+14AAAAASUVORK5CYII='
        ),
        (
            'iVBORw0KGgoAAAANSUhEUgAAAQAAAAEACAYAAABccqhmAAABFUlEQVR42u3BMQEAAADCoPVP7WsIoAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAeAMBPAAB2ClDBAAAAABJRU5E'
            'rkJggg=='
        ),
    ),
    'brother': (
        (
            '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'
            'pwAAAABJRU5ErkJggg=='
        ),
        (
            'iVBORw0KGgoAAAANSUhEUgAAAQAAAAEACAYAAABccqhmAAABFUlEQVR42u3BMQEAAADCoPVP7WsIoAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'
            'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAeAMBPAAB2ClDBAAAAABJRU5E'
            'rkJggg=='
        ),
    ),
}


CLAY = {
    'crooked': '321e21 512925 713831 914631 b25c3c cf7951 e49b68 f4bd88',
    'stone': '251e20 413532 584941 756351 938069 ae9b80 ceb996 e6d2ae',
    'brother': '412924 644035 895a46 b67e60 ce9a76 e4b990 f3d6ab ffe8c6',
    'fire': '190f16 2c1b20 462326 69302a 90382a b44c2b e0763b ffa74e',
}
WOOD = '24161a 402323 633325 864429 aa6630 d59047 eaa959 f3c989'
PAPER = '432a22 67402d 936142 b78351 d4aa6d edcb8c f6dfa9 fff0c9'
FLAME = '291518 532026 942c17 d23e10 fa640c ff9e18 ffe059 fffac1'


# Each row is one course of the broken kiln wall, from soot to white heat.
HEART = (
    '010021000', '043032020', '054254340', '145465521',
    '356567641', '156777655', '035777650', '045676530',
    '003675300', '002565100', '001454000', '000352000',
    '000241000', '000130000', '000020000', '000000000',
)
SOOT = '100f11 1c1819 2e211d 472d21 69402a 905534 b97446 e39c63'
COLD = '100f11 19181a 262427 363132 453e3a 564b43 68594b 876f57'


def torn(role, side, x, y, w, h):
    # The breaks only expose one face of each underlying sheet.
    chip = (0, 1, 0, -1, 0, 0, 1)[y % 7]
    if role == 'back':
        edge = 5 + chip + (1 if y < 4 else 0)
        return side == 'back' and abs(2*x-w+1) <= 2*edge and y < h-1+(x % 3 == 1)
    if role == 'cheek':
        return True
    if role == 'waist':
        return side == 'back' and y < h//2+2 and x < w//2-y//2+chip
    if role == 'chest':
        return side == 'front' and x < w*.63-y*.85+chip and x > y-2
    if role == 'arm_left':
        return side == 'front' and x <= (h-y)*w//h+chip and y > 1+x//2
    if role == 'arm_right':
        return side == 'back' and y > h//3 and x > w-1-y*w//h+chip
    if role == 'fore_left':
        return side == 'back' and x < w*2//3-y+chip
    return side == 'front' and x >= w//4+y+chip


def paint(name):
    rng = Random(name)
    skin, glow = [Image.open(BytesIO(base64.b64decode(data))).convert('RGBA')
                  for data in INLAYS[name]]

    def face(material, u, v, width, h, side):
        m, _, role = material.partition('_')
        # Keep the original sampling width on the two narrowed chest slabs.
        # This preserves the exact ember pattern on the crown and cuffs.
        w = 5 if role.startswith('rim') and width == 3 else width
        page = m in ('page', 'ash')
        ramp = PAPER if page else WOOD if m == 'wood' else CLAY[name]
        palette = [bytes.fromhex(c) for c in ramp.split()]
        heat = [bytes.fromhex(c) for c in FLAME.split()]
        # Sample dents before cutting the paper edges.
        marks = [(rng.randrange(w), rng.randrange(h), rng.choice((2, 3, 4)))
                 for _ in range(w*h//31 + 1)]
        grain = [rng.choice((-1, 0, 0, 1)) for _ in range(w)]
        clay = [bytes.fromhex(c) for c in CLAY[name].split()]
        soot = [bytes.fromhex(c) for c in SOOT.split()]
        cold = [bytes.fromhex(c) for c in COLD.split()]
        for y in range(h):
            for x in range(w):
                color = palette
                lit = False
                i = {'dark': 2, 'light': 5, 'coal': 1}.get(m, 4)

                if page:
                    i = 5 + (x < 2) - (y >= h-2) - (x == w-1)
                    if y % 3 == 1 and 0 < x < w-1 and rng.random() < .72:
                        i -= rng.choice([2, 3, 4])
                    if m == 'ash' and y < h*.4 + grain[x]:
                        color = heat
                        i = max(0, 5 - abs(y - int(h*.24) - grain[x])*2)
                        lit = i >= 4
                elif m == 'wood':
                    i = 3 + grain[x] + (x == 0) - (x == w-1)
                    if y % 9 in (1, 2):
                        i += 2 if y % 9 == 1 else -2
                elif m == 'kiln':
                    color = heat
                    # A white hot root with separate tongues above it.
                    level = [2, 6, 4, 8, 5, 7, 3, 6, 2][x % 9]
                    i = min(7, max(0, int(level + 7*y/h - 5)))
                    if y == h-1:
                        i = 2
                    lit = i >= 3
                else:
                    # Advance the original grain sequence so the fixed flames stay intact.
                    rng.randrange(15)
                    if m == 'mask' and side == 'front':
                        if y == 1 and x in (1, 2, 3, 4, 7, 8, 9, 10):
                            i = 0
                        if y == 2 and x in (2, 3, 8, 9):
                            color, i, lit = heat, 6, True
                        if y == 4 and 3 <= x <= 8:
                            i = 1
                    if side == 'front' and (m, w, h) == ('light', 7, 9) and name == 'crooked':
                        if y in (2, 3, 4) and 1 <= x <= 4:
                            i = 0
                            if x == 3 and y > 2:
                                color, i, lit = heat, 5, True
                    if name == 'stone' and m == 'dark' and w == 12 and h == 6 and side == 'front':
                        i = 0
                        if y == 1 and x in (2, 3, 8, 9):
                            color, i, lit = heat, 5, True
                if x >= width:
                    continue
                exposed = m == 'page' and torn(role, side, x, y, w, h)
                if m == 'page' and not exposed:
                    color, i = clay, 3 if role == 'waist' else 4
                if role == 'waist' and name == 'brother' and not exposed:
                    i = 4
                if role == 'hip':
                    i = 3 if name != 'brother' else 4
                if role == 'peg' and y > h-5:
                    color, i = clay, 4 if name == 'brother' else 3
                if role == 'back' and exposed and abs(2*x-w+1) <= 8:
                    i = 6
                if role == 'hand':
                    color = soot if name == 'fire' else clay
                    i = 3 if y < h-1 else 2
                    if name == 'brother':
                        i = 2
                    if side == 'back' and width == 7 and x in (0, 6):
                        i = 2
                if name == 'fire':
                    if role == 'heart':
                        color = heat
                        i = int(HEART[y][x]) if side == 'front' else 0
                        lit = i >= 3
                        if i <= 1:
                            color = soot
                    elif role.startswith('rim'):
                        distance = x if role == 'rim_r' else width-1-x
                        if side == 'front':
                            i = [0, 1, 3, 5][distance]
                        elif side in ('left', 'right'):
                            i = min(5, 1+x if side == 'left' else width-x)
                        else:
                            i = 1
                        color = soot
                    elif role == 'core' or (role == 'waist' and side == 'front'):
                        color, i = soot, 1
                    elif role == 'cold':
                        color, i = cold, min(i, 4)
                    elif ((role == 'smoke' and m != 'ash') or
                          (role.startswith('arm') and not exposed)):
                        color, i = soot, min(i, 4)
                rgb = color[min(7, max(0, i))]
                if not lit and m in ('light', 'clay', 'coal', 'dark', 'mask', 'page') and not exposed:
                    # Broad flat slabs. Narrow edge lighting and one shallow
                    # thumb sweep with a raised lip, plus an occasional pit.
                    delta = 12 if y == 0 else -17 if y == h-1 else 0
                    if width >= 5 and h >= 5 and 0 < y < h-1:
                        a, b, radius = marks[0]
                        sweep = h//3 + ((x if a%2 else w-x)+b%3)//4
                        if a%radius < x < w-1 and y in (sweep, sweep+1):
                            delta = -12 if y == sweep else 7
                        if x == a and y == b:
                            delta = -19
                    rgb = tuple(max(0, min(255, c+delta)) for c in rgb)
                pixel = (*rgb, 255)
                skin.putpixel((u+x, v+y), pixel)
                if lit:
                    glow.putpixel((u+x, v+y), pixel)

    for material, u, v, w, h, d in LAYOUT[name]:
        face(material, u+d, v, w, d, 'top')
        face(material, u+d+w, v, w, d, 'bottom')
        for side, width in [('right', d), ('front', w), ('left', d), ('back', w)]:
            face(material, u, v+d, width, h, side)
            u += width
    skin.save(OUT / f'rough_draft_{name}.png')
    glow.save(OUT / f'rough_draft_{name}_glow.png')


if __name__ == '__main__':
    for body in LAYOUT:
        paint(body)
