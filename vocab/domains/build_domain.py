import json,sys,glob,re,collections
V='/tmp/vt/app/src/main/assets/'
def existing(lang):
    d=json.load(open(V+{'de':'german','it':'italian'}[lang]+'.json'));return {w['word'].lower() for lv in d['levels'].values() for l in lv for w in l['words']}
def load_ex(fn):
    m={}
    for l in open(fn):
        p=l.rstrip('\n').split('|')
        if len(p)==7:m[p[0]]=p
    return m
def build(lang,langname,dom,domAr,src,exfn,out):
    ex=load_ex(exfn);S=existing(lang)
    rows=[json.loads(l) for l in open(src)]
    words=[];dup=[];noex=[]
    seen=set()
    for r in rows:
        if r['lang']!=lang or r['domain']!=dom:continue
        t=r['term']
        if any(x.strip() in S for x in t.lower().split('/')) or t.lower() in seen:dup.append(t);continue
        e=ex.get(t)
        if not e:noex.append(t);continue
        seen.add(t.lower())
        words.append((r,e))
    lv=collections.OrderedDict((k,[]) for k in ['A1','A2','B1','B2','C1'])
    for r,e in words:lv.setdefault(r['level'],[]).append((r,e))
    levels={};n=0
    for L,items in lv.items():
        lessons=[]
        for i in range(0,len(items),20):
            chunk=items[i:i+20];ws=[]
            for r,e in chunk:
                n+=1
                art=r['article'] if r['article'] else None
                if lang=='de' and art and '/' in art: art=None
                ws.append({"id":f"{lang}-{dom.replace(' ','-')}-{n:04d}","word":r['term'],"articleGender":art,"meaningEn":r['en'],"meaningAr":r['ar'],"ar":r['ar'],"ar_source":"authored","senses":[
                  {"context":"spoken","meaningEn":r['en'],"meaningAr":r['ar'],"example":e[1],"exampleEn":e[2],"exampleAr":e[3]},
                  {"context":"written / formal","meaningEn":r['en'],"meaningAr":r['ar'],"example":e[4],"exampleEn":e[5],"exampleAr":e[6]}],
                  "partOfSpeech":"noun","level":L,"ipa":r.get('ipa',''),"domain":dom})
            lessons.append({"id":f"{lang}-{dom.replace(' ','-')}-{L.lower()}-{i//20+1:02d}","title":f"{L} - {dom.title()} #{i//20+1:02d}","titleAr":f"{L} - {domAr} #{i//20+1:02d}","words":ws})
        if lessons:levels[L]=lessons
    json.dump({"language":langname,"domain":dom,"levels":levels},open(out,'w'),ensure_ascii=False,indent=1)
    print(lang,dom,'words',n,'dup-dropped',dup,'no-examples',noex)
if __name__=='__main__':
    D='/downloads/domain/'
    build('de','German','medical','الطب',D+'medical_de_batch1.jsonl',D+'ex_med_de.txt',D+'domain_medical_german.json')
    build('it','Italian','medical','الطب',D+'medical_it_batch1.jsonl',D+'ex_med_it.txt',D+'domain_medical_italian.json')
