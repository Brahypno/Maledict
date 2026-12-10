"""Hand-painted wing islands. Coordinates start at the socket and follow each vane."""

import json

WING_INKS = ('747989', 'bdc4d0', 'edf0f4', 'fafbf9', 'fffffe')
BONE_VANES = {
    'wing': (80, 12), 'wing_middle': (80, 12), 'wing_low': (88, 12),
    'wing_trailing': (64, 10), 'wing_hook': (28, 8), 'wing_spur': (24, 6),
}


# Values run from the cool contact shadow in the fork to the chalk-white ridge.
# The closer spacings near the top let a highlight taper into the lit plane.
BONE_INKS = (
    '636779', '858c9d', 'a4adbe', 'c3cad4', 'd9dfe6', 'e7ebee',
    'eef1f3', 'f3f5f5', 'f7f8f6', 'fafbf9', 'fdfdfb', 'fffffe',
)

# Cross sections in arc-length order: U, ridge centre, breadth of the lit
# plane, value on the crest, V of the fork hollow. The geometry's keel is at
# V=.38. Its painted ridge broadens under a fork and dies into the outer tip.
_BONE_SECTIONS = {
    'wing': (
        (0, .39, .17, 4.0, .73), (.09, .40, .21, 6.0, .74),
        (.19, .42, .25, 8.2, .68), (.28, .35, .28, 9.9, .65),
        (.38, .32, .30, 10.6, .72), (.49, .37, .23, 8.4, .76),
        (.58, .43, .18, 7.3, .67), (.68, .40, .20, 8.2, .63),
        (.78, .34, .24, 9.4, .70), (.90, .30, .16, 8.3, .74),
        (1, .36, .11, 5.1, .82),
    ),
    'wing_low': (
        (0, .41, .14, 4.3, .74), (.10, .38, .20, 6.7, .74),
        (.23, .32, .27, 9.7, .64), (.33, .34, .31, 10.4, .69),
        (.46, .41, .24, 8.2, .75), (.56, .45, .18, 7.0, .69),
        (.67, .44, .18, 7.8, .63), (.78, .39, .21, 9.0, .70),
        (.88, .32, .15, 8.1, .73), (1, .31, .10, 5.2, .81),
    ),
    'wing_middle': (
        (0, .39, .15, 4.0, .69), (.22, .36, .23, 7.4, .63),
        (.52, .45, .24, 8.4, .74), (.76, .37, .16, 6.8, .68),
        (1, .29, .12, 5.0, .78),
    ),
    'wing_trailing': (
        (0, .42, .16, 3.8, .76), (.24, .43, .19, 6.6, .64),
        (.45, .36, .24, 8.1, .68), (.74, .30, .19, 7.4, .76),
        (1, .36, .10, 4.7, .79),
    ),
    'wing_hook': (
        (0, .46, .16, 4.1, .70), (.38, .42, .24, 7.4, .64),
        (.72, .32, .19, 7.9, .73), (1, .32, .12, 5.2, .79),
    ),
    'wing_spur': (
        (0, .42, .19, 3.9, .73), (.38, .38, .19, 6.5, .68),
        (.70, .30, .22, 7.5, .76), (1, .32, .12, 4.7, .79),
    ),
}


def bone_section(stations, coordinate):
    """Interpolate a cross section or a single tone between painted stops."""
    for left, right in zip(stations, stations[1:]):
        if coordinate <= right[0]:
            weight = (coordinate - left[0]) / (right[0] - left[0])
            return tuple(a + (b - a) * weight for a, b in zip(left[1:], right[1:]))
    return stations[-1][1:]


def bone_pixels(role, face, width, height):
    if face.startswith('cap'):
        return [BONE_INKS[2 if face == 'cap0' else 4]] * (width * height)

    pixels = [''] * (width * height)
    for x in range(width):
        u = (x + .5) / width
        ridge, breadth, crest, hollow = bone_section(_BONE_SECTIONS[role], u)
        # The root sits under the socket. Past the first fork the outside lip
        # picks up a little reflected light, while the underside remains matte.
        daylight = min(1, u / .24, (1.06 - u) / .18)
        if face == 'front':
            bank = 4.0 + 1.2 * daylight
            profile = (
                (0, 2.5 + 1.2 * daylight),
                (ridge - breadth * .68, bank),
                (ridge - breadth * .25, bank + (crest - bank) * .72),
                (ridge, crest), (ridge + breadth * .20, crest - .38),
                (ridge + breadth * .65, bank + (crest - bank) * .44),
                (hollow, 2.3 + .75 * daylight),
                (hollow + (1 - hollow) * .45, 3.0 + .9 * daylight),
                (1, 2.4 + .8 * daylight),
            )
        else:
            # The rear face gets a wider reflected plane. Both dark faces
            # meet the long front edges at similar values around the section.
            reflected = (4.3 if face == 'back' else 3.7) + .75 * daylight
            profile = (
                (0, 2.4 + .8 * daylight), (.20, 2.8 + daylight),
                (ridge + .12, reflected), (hollow, reflected - .75),
                (1, 1.7 + .65 * daylight),
            )
        for y in range(height):
            value, = bone_section(profile, (y + .5) / height)
            pixels[y * width + x] = BONE_INKS[round(value)]
    return pixels


def socket_pixels(face, width, height):
    # Four continuous faces on a tapered fitting. V goes away from the body.
    # The raised heel of a single clamp ends in one diagonal seating seam.
    shell = WING_INKS
    colors = []
    for y in range(height):
        v = (y + .5) / height
        for x in range(width):
            u = (x + .5) / width
            if face.startswith('cap'):
                shade = 1 if face == 'cap0' else 2
            else:
                lane = int(face[-1])
                lit = (3, 2, 1, 2)[lane]
                # Endpoints agree on adjacent lanes so the edge of the forged
                # clasp runs once around both tubes without four separate boxes.
                levels = (.21, .27, .32, .24, .21)
                end = levels[lane] * (1-u) + levels[lane+1] * u
                if v < end - .10:
                    shade = max(1, lit-1)
                elif v < end:
                    shade = lit
                elif v < end + .08:
                    shade = 0
                else:
                    shade = lit
                    if lane == 2 and v > .55:
                        shade = 2
            colors.append(shell[shade])
    return colors


def refine_wing_sockets(atlas, meshes):
    # The shoulder bridge and wing socket previously shared an island. Give
    # the socket its own painted face after the other UVs have been assigned.
    size=atlas.size
    rows=[0]*size
    for region in atlas.regions.values():
        mask=((1<<region['width'])-1)<<region['x']
        for y in range(region['y'],region['y']+region['height']):
            rows[y]|=mask
    def allocate(key,w,h):
        for y in range(size-h-2,-1,-1):
            occupied=0
            for row in rows[y:y+h+2]:
                occupied|=row
            for x in range(size-w-1):
                mask=((1<<(w+2))-1)<<x
                if occupied&mask:
                    continue
                for yy in range(y,y+h+2):
                    rows[yy]|=mask
                return x+1,y+1
        raise ValueError('No atlas space for '+key)

    # Allocate sockets first to keep their positions stable. The long bones
    # then get independent native grids in the unused half of the atlas.
    sizes = {'wing_low': (208, 28), 'wing': (198, 28),
             'wing_middle': (144, 20), 'wing_trailing': (120, 16)}
    sockets = [obj for obj in meshes if obj.name.startswith('Shared wing root')]
    bones = [obj for obj in meshes if obj.name.startswith(
        ('High crescent', 'Low crescent', 'Middle crescent', 'Trailing crescent'))]
    for obj in sockets + bones:
        islands=json.loads(obj['surface_islands'])
        for poly in obj.data.polygons:
            old=atlas.regions[islands[poly.index]]
            face=old['surface']
            role=old['name'].split(':')[1]
            is_bone=role in sizes
            if is_bone and face != 'front':
                continue
            key='wing_detail:'+old['name']
            new=atlas.regions.get(key)
            if new is None:
                w,h=sizes[role] if is_bone else (old['width']*2,old['height']*2)
                x,y=allocate(key,w,h)
                new=dict(old,name=key,x=x,y=y,width=w,height=h,source='wing_surface_detail')
                atlas.regions[key]=new
                pixels=bone_pixels(role,face,w,h) if is_bone else socket_pixels(face,w,h)
                for iy in range(h):
                    for ix in range(w):
                        offset=((y+iy)*size+x+ix)*4
                        atlas.base[offset:offset+4]=[c/255 for c in bytes.fromhex(pixels[iy*w+ix])]+[1]
            for loop in poly.loop_indices:
                uv=obj.data.uv_layers.active.data[loop].uv
                u=(uv.x*size-old['x']-.5)/(old['width']-1)
                v=(uv.y*size-old['y']-.5)/(old['height']-1)
                uv.x=(new['x']+.5+u*(new['width']-1))/size
                uv.y=(new['y']+.5+v*(new['height']-1))/size
            islands[poly.index]=key
        obj['surface_islands']=json.dumps(islands)


# U=.43 follows the raised shaft on the mesh. A broad lit vane and a narrow
# shaded vane belong to this one quill, including when the mesh sheds.
def feather_pixels(name, material, width, height, seed):
    kind, index = name.split(':', 1)[-1].rsplit(' ', 1)
    primary = kind.startswith('Fanned')
    dorsal = kind.startswith('Dorsal')
    strongest = primary and int(index) in (1, 3, 6)
    colors = []
    for y in range(height):
        v = (y + .5) / height
        for x in range(width):
            u = (x + .5) / width
            # The shadow cast by the next covert runs across the shoulder.
            shoulder = .17 + .20 * abs(u - .43)
            shade = 1 if dorsal else 2
            if .43 <= u < .82 - .16 * v and v > shoulder:
                shade = 2 if dorsal else 3
            if u < .24 or v < shoulder:
                shade = 1
            if u < .12 and v < .65 or v < .12:
                shade = 0
            if abs(u - .43) < .052 * (1 - .5 * v) and shoulder < v < .92:
                shade = 4 if strongest and .35 < v < .78 else 3
            clear = x in (0, width - 1) and (y + seed) % 9 < 2
            if material == 11 and y > 23 and x > 12 and y % 6 < 3:
                clear = True
            colors.append((WING_INKS[shade], 0 if clear else 1))
    return colors
