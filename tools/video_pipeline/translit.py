import re
C={'ب':'b','پ':'p','ت':'t','ث':'s','ج':'j','چ':'č','ح':'h','خ':'x','د':'d','ذ':'z','ر':'r','ز':'z','ژ':'ž','س':'s','ش':'š','ص':'s','ض':'z','ط':'t','ظ':'z','ع':"'",'غ':'q','ف':'f','ق':'q','ک':'k','گ':'g','ل':'l','م':'m','ن':'n','ء':"'"}
V={'\u064E':'a','\u0650':'e','\u064F':'o'}
EXC={'نَه':'na','جِلُو':'jelo','بُرو':'boro','می‌خواهَد':'mi-xāhad','و':'va','دو':'do','تو':'to','چون':'čon','روی':'ru-ye','توی':'tu-ye'}
VOW='aeoāiu'
def tr(word):
    plain=re.sub('[\u064B-\u0652]','',word)
    if word in EXC: return EXC[word]
    if plain in ('دو','تو','و','چون','روی','توی'): return EXC[plain]
    s=re.sub('([\u064E\u0650\u064F])\u0651','\u0651\\1',word); out=''; i=0; n=len(s)
    def nxt(j): return s[j] if j<n else ''
    while i<n:
        ch=s[i]; d=nxt(i+1)
        if ch=='\u200c':
            # ezafe ye after ZWNJ
            if s[i+1:i+3]=='ی\u0650' and i+3>=n: out+='-ye'; i+=3; continue
            out+='-'; i+=1; continue
        if ch in V:
            if ch=='\u0650' and i==n-1 and out and out[-1] not in VOW: out+='-e'
            else: out+=V[ch]
            i+=1; continue
        if ch=='\u0651': # shadda: double the last consonant
            if out and out[-1] in VOW: out=out[:-1]+out[-2]+out[-1]
            else: out+=out[-1]
            i+=1; continue
        if ch=='\u064B': out=out[:-1]+'an' if out.endswith('ā') else out+'an'; i+=1; continue
        if ch=='آ': out+='ā'; i+=1; continue
        if ch=='ا':
            start = i==0 or s[i-1]=='\u200c'
            if d in V: out+=V[d]; i+=2; continue
            if d=='\u064B': out+='an'; i+=2; continue
            if start and d=='ی': out+='i'; i+=2; continue
            if start and d=='و': out+='u'; i+=2; continue
            out+='ā'; i+=1; continue
        if ch=='و':
            if d in V or d=='\u0651' or i==0: out+='v'; i+=1; continue
            if out and out[-1] in VOW: out+='v'; i+=1; continue
            out+='u'; i+=1; continue
        if ch=='ی':
            if d=='\u0650' and i+2==n: out+=('-ye' if out and out[-1] in 'āu' else 'i-ye'); i+=2; continue
            if d in V or i==0 or s[i-1]=='\u200c' or (out and out[-1] in 'aeoāu'): out+='y'; i+=1; continue
            if d=='ا': out+='iy'; i+=1; continue
            out+='i'; i+=1; continue
        if ch=='ه':
            if i==n-1 or nxt(i+1)=='\u200c':
                prev=s[i-1]
                out+= '' if prev=='\u0650' else ('h' if prev in V or prev in 'اآ' else 'e')
                i+=1; continue
            out+='h'; i+=1; continue
        out+=C.get(ch,ch); i+=1
    return out
def sentence(s):
    return re.sub(r'[\u0621-\u0652\u0670-\u06D3\u200c]+', lambda m: tr(m.group(0)) if re.search('[آ-ی]',m.group(0)) else m.group(0), s).replace('،',',').replace('؛',';').replace('؟','?')
